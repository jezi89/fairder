package me.jvdz.fairder.api.entities;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "file_documents")
public class FileDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] content;

    @CreationTimestamp private LocalDateTime uploadedAt;

    protected FileDocument() {
        // Required by JPA to reconstruct the entity from the database.
    }

    public FileDocument(
            User owner,
            DocumentType documentType,
            String fileName,
            String contentType,
            byte[] content) {
        this.owner = owner;
        this.documentType = documentType;
        this.fileName = fileName;
        this.contentType = contentType;
        // byte[] array is meestal mutabel, dus we maken een kopie om de originele data te
        // beschermen.
        // content.clone() maakt een losse kopie van de byte-array in het geheugen. De originele
        // content in FileDocument blijft daardoor veilig.
        this.content = content.clone();
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getContent() {
        return content.clone();
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
