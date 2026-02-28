package com.cts.application.demo.controller;

import com.cts.application.demo.dto.ApplicationRequest;
import com.cts.application.demo.dto.DocumentMetadataResponse;
import com.cts.application.demo.dto.StatusUpdateRequest;
import com.cts.application.demo.model.Application;
import com.cts.application.demo.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;

    @PostMapping
    public Application createApplication(@org.springframework.web.bind.annotation.RequestBody ApplicationRequest request) {
        return applicationService.createApplication(request);
    }

    @GetMapping
    public Page<Application> getApplications(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "100") int size,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) String insuranceType,
                                             @RequestParam(required = false) String productType) {
        return applicationService.getAllApplications(page, size, status, insuranceType, productType);
    }

    @GetMapping("/{applicationId}")
    public Application getApplicationById(@PathVariable Long applicationId) {
        return applicationService.getApplicationById(applicationId);
    }

    @PatchMapping("/{applicationId}")
    public Application updateApplicationStatus(@PathVariable Long applicationId,
                                                @RequestBody StatusUpdateRequest request) {
        return applicationService.updateStatus(applicationId, request.status(), request.notes());
    }

    @GetMapping("/customer/{customerId}")
    public Page<Application> getApplicationsByCustomer(@PathVariable Long customerId,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "100") int size,
                                                       @RequestParam(required = false) String insuranceType) {
        return applicationService.getApplicationsByCustomer(customerId, page, size, insuranceType);
    }

    @GetMapping("/status/{status}")
    public Page<Application> getApplicationsByStatus(@PathVariable String status,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        return applicationService.getApplicationsByStatus(status, page, size);
    }

    @PostMapping(value = "/{applicationId}/documents/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentMetadataResponse uploadDocument(@PathVariable Long applicationId,
                                                   @RequestPart("file") MultipartFile file,
                                                   @RequestParam("documentType") String documentType) {
        return applicationService.uploadDocument(applicationId, file, documentType);
    }

    @GetMapping("/{applicationId}/documents")
    public List<DocumentMetadataResponse> getDocuments(@PathVariable Long applicationId) {
        return applicationService.getDocuments(applicationId);
    }

    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable Long documentId) {
        byte[] bytes = applicationService.downloadDocumentBytes(documentId);
        HttpHeaders headers = applicationService.buildDownloadHeaders(documentId);
        return ResponseEntity.ok()
            .headers(headers)
            .body(bytes);
    }

    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<String> deleteDocument(@PathVariable Long documentId) {
        applicationService.deleteDocument(documentId);
        return ResponseEntity.ok("Document deleted successfully");
    }
}
