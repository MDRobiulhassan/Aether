package com.aether.controlplane.project.controller;

import com.aether.controlplane.project.dto.request.apikey.CreateApiKeyRequest;
import com.aether.controlplane.project.service.ApiKeyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping
    public ResponseEntity<?> createApiKey(@Valid @RequestBody CreateApiKeyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(apiKeyService.createApiKey(request));
    }

    @GetMapping
    public ResponseEntity<?> listApiKeys(
        @RequestParam(name = "page", defaultValue = "0") @Min(0) int pageNumber,
        @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int pageSize) {
        return ResponseEntity.ok(apiKeyService.listApiKeys(pageNumber, pageSize));
    }

    @DeleteMapping("/{apiKeyId}")
    public ResponseEntity<?> revokeApiKey(@PathVariable UUID apiKeyId) {
        apiKeyService.revokeApiKey(apiKeyId);
        return ResponseEntity.noContent().build();
    }
}
