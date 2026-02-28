package com.cts.application.demo.service;

import com.cts.application.demo.dto.ApplicationRequest;
import com.cts.application.demo.dto.DocumentMetadataResponse;
import com.cts.application.demo.model.Application;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ApplicationService {
    Application createApplication(ApplicationRequest request);

    Page<Application> getAllApplications(int page, int size, String status, String insuranceType, String productType);

    Page<Application> getApplicationsByCustomer(Long customerId, int page, int size, String insuranceType);

    Application getApplicationById(Long applicationId);

    Application updateStatus(Long applicationId, String status, String notes);

    Page<Application> getApplicationsByStatus(String status, int page, int size);

    DocumentMetadataResponse uploadDocument(Long applicationId, MultipartFile file, String documentType);

    List<DocumentMetadataResponse> getDocuments(Long applicationId);

    /** Returns raw file bytes suitable for download. */
    byte[] downloadDocumentBytes(Long documentId);

    /** Headers for download (Content-Type, Content-Disposition). */
    org.springframework.http.HttpHeaders buildDownloadHeaders(Long documentId);

    void deleteDocument(Long documentId);
}
