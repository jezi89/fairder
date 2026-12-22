package me.jvdz.fairder.api.repositories;

import me.jvdz.fairder.api.entities.FileDocument;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileDocumentRepository extends JpaRepository<FileDocument, Long> {

    List<FileDocument> findByOwnerIdOrderByUploadedAtDesc(Long ownerId);
}
