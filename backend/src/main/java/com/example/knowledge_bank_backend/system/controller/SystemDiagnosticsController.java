package com.example.knowledge_bank_backend.system.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/system")
public class SystemDiagnosticsController {
    private final JdbcTemplate jdbc;
    private final Path storageRoot;

    public SystemDiagnosticsController(JdbcTemplate jdbc,
            @Value("${knowledge-bank.storage.root:./knowledge-bank-files}") String storageRoot) {
        this.jdbc=jdbc;
        this.storageRoot=Paths.get(storageRoot).toAbsolutePath().normalize();
    }

    @GetMapping("/health")
    public Map<String,Object> health() {
        Map<String,Object> result=new LinkedHashMap<>();
        result.put("timestamp",Instant.now().toString());
        try { jdbc.queryForObject("SELECT 1",Integer.class); result.put("database","UP"); }
        catch(Exception ex) { result.put("database","DOWN"); }
        try {
            Files.createDirectories(storageRoot);
            result.put("fileStorage",Files.isWritable(storageRoot)?"UP":"DOWN");
            result.put("storageRoot",storageRoot.toString());
        } catch(Exception ex) { result.put("fileStorage","DOWN"); }
        result.put("status","UP".equals(result.get("database")) && "UP".equals(result.get("fileStorage"))?"UP":"DEGRADED");
        return result;
    }
}
