package com.example.knowledge_bank_backend.storage.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class FileStorageService {
    private static final long MAX_FILE_SIZE = 25L * 1024L * 1024L;
    private final JdbcTemplate jdbc;
    private final Path storageRoot;

    public FileStorageService(JdbcTemplate jdbc,
            @Value("${knowledge-bank.storage.root:./knowledge-bank-files}") String storageRoot) {
        this.jdbc = jdbc;
        this.storageRoot = Paths.get(storageRoot).toAbsolutePath().normalize();
    }

    @Transactional
    public Map<String, Object> upload(long workspaceId, long itemId, Long userId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Choose a non-empty file.");
        if (file.getSize() > MAX_FILE_SIZE) throw new IllegalArgumentException("Maximum upload size is 25 MB.");
        Integer exists = jdbc.queryForObject(
                "SELECT COUNT(*) FROM knowledge_items WHERE item_id=? AND workspace_id=?",
                Integer.class, itemId, workspaceId);
        if (exists == null || exists == 0) throw new IllegalArgumentException("Knowledge item was not found in this workspace.");

        String original = Optional.ofNullable(file.getOriginalFilename()).orElse("attachment");
        original = Paths.get(original).getFileName().toString();
        String extension = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0 && dot < original.length() - 1) extension = original.substring(dot).replaceAll("[^A-Za-z0-9.]", "");
        String storedName = UUID.randomUUID() + extension;
        Path directory = storageRoot.resolve(Long.toString(workspaceId)).resolve(Long.toString(itemId)).normalize();
        if (!directory.startsWith(storageRoot)) throw new IllegalArgumentException("Invalid storage path.");
        Files.createDirectories(directory);
        Path destination = directory.resolve(storedName).normalize();
        if (!destination.startsWith(storageRoot)) throw new IllegalArgumentException("Invalid storage path.");
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        String relative = storageRoot.relativize(destination).toString().replace('\\', '/');
        String contentType = Optional.ofNullable(file.getContentType()).orElse("application/octet-stream");
        String checksum = sha256(destination);
        try {
            jdbc.update("INSERT INTO stored_files (workspace_id,item_id,uploaded_by_user_id,original_file_name,stored_file_name,relative_path,content_type,file_size,checksum_sha256) VALUES (?,?,?,?,?,?,?,?,?)",
                    workspaceId, itemId, userId, original, storedName, relative, contentType, file.getSize(), checksum);
        } catch (RuntimeException ex) {
            Files.deleteIfExists(destination);
            throw ex;
        }
        Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return getMetadata(id);
    }

    public List<Map<String, Object>> list(long workspaceId, long itemId) {
        return jdbc.queryForList("SELECT file_id,workspace_id,item_id,original_file_name,content_type,file_size,checksum_sha256,created_at FROM stored_files WHERE workspace_id=? AND item_id=? ORDER BY created_at DESC",
                workspaceId, itemId);
    }

    public StoredFile getFile(long fileId) throws IOException {
        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM stored_files WHERE file_id=?", fileId);
        Path path = storageRoot.resolve(String.valueOf(row.get("relative_path"))).normalize();
        if (!path.startsWith(storageRoot) || !Files.isRegularFile(path))
            throw new IllegalArgumentException("Stored file is missing from disk.");
        return new StoredFile(row, path);
    }

    @Transactional
    public void delete(long fileId) throws IOException {
        StoredFile stored = getFile(fileId);
        jdbc.update("DELETE FROM stored_files WHERE file_id=?", fileId);
        Files.deleteIfExists(stored.path());
    }

    private Map<String, Object> getMetadata(long id) {
        return jdbc.queryForMap("SELECT file_id,workspace_id,item_id,original_file_name,content_type,file_size,checksum_sha256,created_at FROM stored_files WHERE file_id=?", id);
    }

    private String sha256(Path path) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (var in = Files.newInputStream(path)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) > 0) digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable.", e);
        }
    }

    public record StoredFile(Map<String, Object> metadata, Path path) {}
}
