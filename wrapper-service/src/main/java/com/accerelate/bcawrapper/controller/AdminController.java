package com.accerelate.bcawrapper.controller;

import com.accerelate.bcawrapper.model.ServiceDefinition;
import com.accerelate.bcawrapper.registry.ServiceRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Onboards/updates/removes downstream services at runtime.
 * Adding a new BCA tab's data source is a single POST here - no wrapper
 * code change or restart required.
 */
@RestController
@RequestMapping("/api/admin/services")
public class AdminController {

    private final ServiceRegistry registry;

    public AdminController(ServiceRegistry registry) {
        this.registry = registry;
    }

    @GetMapping
    public List<ServiceDefinition> listServices() {
        return registry.list();
    }

    @PostMapping
    public ResponseEntity<ServiceDefinition> registerService(@RequestBody ServiceDefinition definition) {
        registry.register(definition);
        return ResponseEntity.status(HttpStatus.CREATED).body(definition);
    }

    @PutMapping("/{tabId}")
    public ResponseEntity<ServiceDefinition> updateService(@PathVariable String tabId,
                                                            @RequestBody ServiceDefinition definition) {
        definition.setTabId(tabId);
        registry.register(definition);
        return ResponseEntity.ok(definition);
    }

    @DeleteMapping("/{tabId}")
    public ResponseEntity<Map<String, Object>> removeService(@PathVariable String tabId) {
        boolean removed = registry.remove(tabId);
        return removed
                ? ResponseEntity.ok(Map.of("removed", true, "tabId", tabId))
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("removed", false, "tabId", tabId));
    }
}
