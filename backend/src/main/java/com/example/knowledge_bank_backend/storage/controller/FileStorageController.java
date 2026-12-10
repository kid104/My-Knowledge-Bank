package com.example.knowledge_bank_backend.storage.controller;

import com.example.knowledge_bank_backend.storage.service.FileStorageService;
import com.example.knowledge_bank_backend.storage.service.FileStorageService.StoredFile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class FileStorageController {
    private final FileStorageService service;
    public FileStorageController(FileStorageService service) { this.service = service; }

    @PostMapping(value="/workspaces/{workspaceId}/knowledge-items/{itemId}/files", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String,Object>> upload(@PathVariable long workspaceId, @PathVariable long itemId,
            @RequestParam(required=false) Long userId, @RequestPart("file") MultipartFile file) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.upload(workspaceId,itemId,userId,file));
    }

    @GetMapping("/workspaces/{workspaceId}/knowledge-items/{itemId}/files")
    public List<Map<String,Object>> list(@PathVariable long workspaceId,@PathVariable long itemId) {
        return service.list(workspaceId,itemId);
    }

    @GetMapping("/files/{fileId}/download")
    public ResponseEntity<FileSystemResource> download(@PathVariable long fileId) throws IOException {
        StoredFile stored=service.getFile(fileId);
        String type=String.valueOf(stored.metadata().get("content_type"));
        String name=String.valueOf(stored.metadata().get("original_file_name"));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(type))
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(name).build().toString())
            .contentLength(java.nio.file.Files.size(stored.path())).body(new FileSystemResource(stored.path()));
    }

    @DeleteMapping("/files/{fileId}")
    public ResponseEntity<Void> delete(@PathVariable long fileId) throws IOException {
        service.delete(fileId);
        return ResponseEntity.noContent().build();
    }
}
