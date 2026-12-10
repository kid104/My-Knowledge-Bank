package com.example.knowledge_bank_backend.search.controller;

import com.example.knowledge_bank_backend.search.service.KnowledgeSearchService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/search")
public class KnowledgeSearchController {
    private final KnowledgeSearchService service;
    public KnowledgeSearchController(KnowledgeSearchService service) { this.service=service; }

    @GetMapping
    public List<Map<String,Object>> search(@PathVariable long workspaceId,
            @RequestParam String query,@RequestParam(defaultValue="30") int limit) {
        return service.search(workspaceId,query,limit);
    }
}
