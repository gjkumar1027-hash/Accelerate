package com.accerelate.bcawrapper.controller;

import com.accerelate.bcawrapper.model.ServiceDefinition;
import com.accerelate.bcawrapper.registry.ServiceRegistry;
import com.accerelate.bcawrapper.service.BcaAggregatorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bca")
public class BcaController {

    private final BcaAggregatorService aggregatorService;
    private final ServiceRegistry registry;

    public BcaController(BcaAggregatorService aggregatorService, ServiceRegistry registry) {
        this.aggregatorService = aggregatorService;
        this.registry = registry;
    }

    @GetMapping("/tabs")
    public List<Map<String, Object>> getTabs() {
        return registry.list().stream()
                .map(def -> Map.<String, Object>of("tabId", def.getTabId(), "label", def.getLabel()))
                .collect(Collectors.toList());
    }

    @GetMapping("/{tabId}")
    public ResponseEntity<?> getTabData(@PathVariable String tabId,
                                         @RequestParam String applicationId) {
        try {
            Map<String, Object> data = aggregatorService.fetchTabData(tabId, applicationId);
            return ResponseEntity.ok(Map.of("tabId", tabId, "applicationId", applicationId, "fields", data));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Failed to fetch data for tab " + tabId + ": " + e.getMessage()));
        }
    }
}
