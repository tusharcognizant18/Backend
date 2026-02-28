package com.cts.application.demo.service;

import com.cts.application.demo.dto.ApplicationRequest;
import com.cts.application.demo.dto.DocumentMetadataResponse;
import com.cts.application.demo.model.Application;
import com.cts.application.demo.model.ApplicationDocument;
import com.cts.application.demo.model.ApplicationStatus;
import com.cts.application.demo.model.RiskComponents;
import com.cts.application.demo.repository.ApplicationDocumentRepository;
import com.cts.application.demo.repository.ApplicationRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;

    private final ApplicationRepository applicationRepository;
    private final ApplicationDocumentRepository documentRepository;

    @Override
    public Application createApplication(ApplicationRequest request) {
        Application application = Application.builder()
            .customerId(request.customerId())
            .name(request.name())
            .email(request.email())
            .dob(request.dob())
            .phone(request.phone())
            .productType(request.productType())
            .coverage(request.coverage())
            .insuranceType(request.insuranceType())
            .vehicleType(request.vehicleType())
            .vehicleYear(request.vehicleYear())
            .drivingHistory(request.drivingHistory())
            .medicalHistory(request.medicalHistory())
            .preExistingConditions(request.preExistingConditions())
            .currentMedications(request.currentMedications())
            .previousClaims(request.previousClaims())
            .appliedDate(request.appliedDate())
            .status(ApplicationStatus.pending)
            .build();

        int age = calculateAge(request.dob());
        int riskScore = calculateRiskScore(
            request.insuranceType(),
            age,
            request.medicalHistory(),
            request.preExistingConditions(),
            request.vehicleType(),
            request.drivingHistory(),
            request.previousClaims()
        );
        double premium = calculatePremium(resolveBasePrice(request.coverage()), request.coverage(), riskScore);
        RiskComponents components = initializeRiskComponents(
            request.insuranceType(),
            age,
            request.medicalHistory(),
            request.preExistingConditions(),
            request.drivingHistory(),
            request.vehicleType(),
            request.previousClaims()
        );

        application.setRiskScore(riskScore);
        application.setPremium(premium);
        application.setRiskComponents(components);

        Application saved = applicationRepository.save(application);

        // Save documents if provided (URLs from Supabase or base64)
        if (request.documents() != null && !request.documents().isEmpty()) {
            for (ApplicationRequest.DocumentData doc : request.documents()) {
                // Prefer Supabase URL, fallback to content (base64)
                String content = (doc.url() != null && !doc.url().isBlank()) ? doc.url() : doc.content();
                ApplicationDocument document = ApplicationDocument.builder()
                    .applicationId(saved.getId())
                    .name(doc.name())
                    .size(doc.size())
                    .type(doc.type() != null ? doc.type() : "application/octet-stream")
                    .content(content)
                    .build();
                documentRepository.save(document);
            }
        }

        return saved;
    }

    @Override
    public Page<Application> getAllApplications(int page, int size, String status, String insuranceType, String productType) {
        Specification<Application> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), ApplicationStatus.fromString(status)));
            }
            if (insuranceType != null && !insuranceType.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("insuranceType")), insuranceType.toLowerCase(Locale.ROOT)));
            }
            if (productType != null && !productType.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("productType")), productType.toLowerCase(Locale.ROOT)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Application> results = applicationRepository.findAll(spec, PageRequest.of(page, size));
        // Populate documents for each application
        results.getContent().forEach(app ->
            app.setDocuments(documentRepository.findByApplicationId(app.getId()))
        );
        return results;
    }

    @Override
    public Page<Application> getApplicationsByCustomer(Long customerId, int page, int size, String insuranceType) {
        Page<Application> results;
        if (insuranceType == null || insuranceType.isBlank()) {
            results = applicationRepository.findByCustomerId(customerId, PageRequest.of(page, size));
        } else {
            results = applicationRepository.findByCustomerIdAndInsuranceType(customerId, insuranceType, PageRequest.of(page, size));
        }
        results.getContent().forEach(app ->
            app.setDocuments(documentRepository.findByApplicationId(app.getId()))
        );
        return results;
    }

    @Override
    public Application getApplicationById(Long applicationId) {
        Application app = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        app.setDocuments(documentRepository.findByApplicationId(applicationId));
        return app;
    }

    @Override
    public Application updateStatus(Long applicationId, String status, String notes) {
        Application application = getApplicationById(applicationId);
        application.setStatus(ApplicationStatus.fromString(status));
        if (notes != null && !notes.isBlank()) {
            application.setRejectionReason(notes);
        }
        return applicationRepository.save(application);
    }

    @Override
    public Page<Application> getApplicationsByStatus(String status, int page, int size) {
        Page<Application> results = applicationRepository.findByStatus(ApplicationStatus.fromString(status), PageRequest.of(page, size));
        results.getContent().forEach(app ->
            app.setDocuments(documentRepository.findByApplicationId(app.getId()))
        );
        return results;
    }

    @Override
    public DocumentMetadataResponse uploadDocument(Long applicationId, MultipartFile file, String documentType) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds 5MB limit");
        }

        // Ensure application exists
        getApplicationById(applicationId);

        String originalName = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "document";
        String mimeType = StringUtils.hasText(file.getContentType()) ? file.getContentType() : "application/octet-stream";

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read uploaded file");
        }

        // Store as data URL so frontend can directly render/open it if needed.
        String base64 = Base64.getEncoder().encodeToString(bytes);
        String dataUrl = "data:" + mimeType + ";base64," + base64;

        ApplicationDocument document = ApplicationDocument.builder()
            .applicationId(applicationId)
            .name(originalName)
            .type(mimeType)
            .size(file.getSize())
            .content(dataUrl)
            .build();

        ApplicationDocument saved = documentRepository.save(document);

        return new DocumentMetadataResponse(
            saved.getName(),
            saved.getSize(),
            saved.getType(),
            "/api/applications/documents/" + saved.getId() + "/download"
        );
    }

    @Override
    public List<DocumentMetadataResponse> getDocuments(Long applicationId) {
        List<ApplicationDocument> documents = documentRepository.findByApplicationId(applicationId);
        return documents.stream()
            .map(doc -> new DocumentMetadataResponse(
                doc.getName(),
                doc.getSize(),
                doc.getType(),
                doc.getContent()
            ))
            .toList();
    }

    /**
     * Returns the real file bytes for download.
     */
    public byte[] downloadDocumentBytes(Long documentId) {
        ApplicationDocument document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));

        String content = document.getContent();
        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document content not found");
        }

        // If stored as data:mime/type;base64,.... decode it.
        if (content.startsWith("data:") && content.contains("base64,")) {
            String base64Part = content.substring(content.indexOf("base64,") + "base64,".length());
            try {
                return Base64.getDecoder().decode(base64Part);
            } catch (IllegalArgumentException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid Base64 document content");
            }
        }

        // Fallback: treat content as plain text bytes.
        return content.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public HttpHeaders buildDownloadHeaders(Long documentId) {
        ApplicationDocument document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getName().replace("\"", "") + "\"");
        headers.set(HttpHeaders.CONTENT_TYPE, document.getType());
        return headers;
    }

    @Override
    public void deleteDocument(Long documentId) {
        if (documentId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document id is required");
        }
        if (!documentRepository.existsById(documentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
        }
        documentRepository.deleteById(documentId);
    }

    private int calculateAge(LocalDate dob) {
        if (dob == null) {
            return 0;
        }
        return Period.between(dob, LocalDate.now()).getYears();
    }

    private int calculateRiskScore(String insuranceType,
                                   int age,
                                   String medicalHistory,
                                   String preExistingConditions,
                                   String vehicleType,
                                   String drivingHistory,
                                   String previousClaims) {
        int score = 0;
        if (age < 25) {
            score += 20;
        } else if (age <= 40) {
            score += 10;
        } else if (age <= 60) {
            score += 15;
        } else {
            score += 25;
        }

        boolean hasClaims = previousClaims != null && !previousClaims.isBlank() && !"none".equalsIgnoreCase(previousClaims);
        if (hasClaims) {
            score += 15;
        }

        String type = insuranceType == null ? "" : insuranceType.toLowerCase(Locale.ROOT);
        if ("motor".equals(type)) {
            score += resolveVehicleRisk(vehicleType);
            score += resolveDrivingHistoryRisk(drivingHistory);
        }
        if ("health".equals(type) || "life".equals(type)) {
            score += resolveHealthRisk(medicalHistory, preExistingConditions);
            score += resolveLifestyleRisk(medicalHistory);
        }

        if (score > 100) {
            score = 100;
        }
        if (score < 0) {
            score = 0;
        }
        return score;
    }

    private double calculatePremium(double basePrice, String coverage, int riskScore) {
        double coverageFactor = switch (coverage == null ? "" : coverage.toLowerCase(Locale.ROOT)) {
            case "basic" -> 1.0;
            case "standard" -> 1.2;
            case "premium" -> 1.5;
            case "comprehensive" -> 1.8;
            default -> 1.0;
        };
        double riskFactor = 1.0 + (riskScore / 100.0) * 0.5;
        return Math.round(basePrice * coverageFactor * riskFactor * 100.0) / 100.0;
    }

    private double resolveBasePrice(String coverage) {
        return switch (coverage == null ? "" : coverage.toLowerCase(Locale.ROOT)) {
            case "basic" -> 5000.0;
            case "standard" -> 8000.0;
            case "premium" -> 12000.0;
            case "comprehensive" -> 15000.0;
            default -> 5000.0;
        };
    }

    private RiskComponents initializeRiskComponents(String insuranceType,
                                                    int age,
                                                    String medicalHistory,
                                                    String preExistingConditions,
                                                    String drivingHistory,
                                                    String vehicleType,
                                                    String previousClaims) {
        boolean hasClaims = previousClaims != null && !previousClaims.isBlank() && !"none".equalsIgnoreCase(previousClaims);
        int claimRisk = hasClaims ? 15 : 0;
        int ageRisk = age < 25 ? 20 : age <= 40 ? 10 : age <= 60 ? 15 : 25;

        String type = insuranceType == null ? "" : insuranceType.toLowerCase(Locale.ROOT);
        int vehicleRisk = 0;
        int drivingRisk = 0;
        int healthRisk = 0;
        int lifestyleRisk = 0;

        if ("motor".equals(type)) {
            vehicleRisk = resolveVehicleRisk(vehicleType);
            drivingRisk = resolveDrivingHistoryRisk(drivingHistory);
        }
        if ("health".equals(type) || "life".equals(type)) {
            healthRisk = resolveHealthRisk(medicalHistory, preExistingConditions);
            lifestyleRisk = resolveLifestyleRisk(medicalHistory);
        }

        return RiskComponents.builder()
            .ageRisk(ageRisk)
            .vehicleRisk(vehicleRisk)
            .healthRisk(healthRisk)
            .drivingHistoryRisk(drivingRisk)
            .claimHistoryRisk(claimRisk)
            .lifestyleRisk(lifestyleRisk)
            .build();
    }

    private int resolveVehicleRisk(String vehicleType) {
        if (vehicleType == null) {
            return 10;
        }
        String type = vehicleType.toLowerCase(Locale.ROOT);
        if (type.contains("bike") || type.contains("sport")) {
            return 20;
        }
        if (type.contains("suv")) {
            return 15;
        }
        if (type.contains("sedan")) {
            return 10;
        }
        return 12;
    }

    private int resolveDrivingHistoryRisk(String drivingHistory) {
        if (drivingHistory == null || drivingHistory.isBlank()) {
            return 5;
        }
        String history = drivingHistory.toLowerCase(Locale.ROOT);
        if (history.contains("dui") || history.contains("accident") || history.contains("violation")) {
            return 20;
        }
        return 10;
    }

    private int resolveHealthRisk(String medicalHistory, String preExistingConditions) {
        int risk = 0;
        if (medicalHistory != null && !medicalHistory.isBlank()) {
            risk += 15;
        }
        if (preExistingConditions != null && !preExistingConditions.isBlank()) {
            risk += 20;
        }
        return risk;
    }

    private int resolveLifestyleRisk(String medicalHistory) {
        if (medicalHistory != null && medicalHistory.toLowerCase(Locale.ROOT).contains("smok")) {
            return 10;
        }
        return 5;
    }
}

