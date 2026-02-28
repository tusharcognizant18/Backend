package com.cts.application.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "application_documents")
public class ApplicationDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Foreign key back to applications.id */
    @Column(name = "applicationId", nullable = false)
    private Long applicationId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "size")
    private Long size;

    @Column(name = "type", nullable = false)
    private String type;

    /**
     * Stores a data URL (data:<mime>;base64,...) or a URL string.
     * Use LONGTEXT in MySQL to avoid truncation for larger files.
     */
    @Lob
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;
}
