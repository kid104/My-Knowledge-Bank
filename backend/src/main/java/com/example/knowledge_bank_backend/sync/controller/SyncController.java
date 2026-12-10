package com.example.knowledge_bank_backend.sync.controller;
import com.example.knowledge_bank_backend.sync.service.SyncService;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/sync") public class SyncController{private final SyncService s;public SyncController(SyncService s){this.s=s;}
@PostMapping("/devices") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> register(@RequestBody Map<String,Object>b){return s.register(b);}
@PostMapping("/devices/{deviceId}/operations") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> push(@PathVariable long deviceId,@RequestBody Map<String,Object>b){return s.push(deviceId,b);}
@GetMapping("/devices/{deviceId}/changes") public List<Map<String,Object>> pull(@PathVariable long deviceId,@RequestParam(defaultValue="0") long after){return s.pull(deviceId,after);}
@PostMapping("/conflicts") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> conflict(@RequestBody Map<String,Object>b){return s.createConflict(b);}
@GetMapping("/workspaces/{workspaceId}/conflicts") public List<Map<String,Object>> conflicts(@PathVariable long workspaceId){return s.conflicts(workspaceId);}
@PostMapping("/conflicts/{conflictId}/resolve") public Map<String,Object> resolve(@PathVariable long conflictId,@RequestBody Map<String,Object>b){return s.resolve(conflictId,b);}}
