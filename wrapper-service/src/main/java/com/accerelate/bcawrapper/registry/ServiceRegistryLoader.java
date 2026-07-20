package com.accerelate.bcawrapper.registry;

import com.accerelate.bcawrapper.model.ServiceDefinition;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

/**
 * Seeds the registry at startup from services-config.json.
 * This file is the initial catalog only - services registered later via
 * POST /api/admin/services live purely in memory and need no file/redeploy.
 */
@Component
public class ServiceRegistryLoader implements ApplicationRunner {

    private final ServiceRegistry registry;
    private final ObjectMapper objectMapper;

    public ServiceRegistryLoader(ServiceRegistry registry, ObjectMapper objectMapper) {
        this.registry = registry;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try (InputStream in = new ClassPathResource("services-config.json").getInputStream()) {
            List<ServiceDefinition> seeded = objectMapper.readValue(in, new com.fasterxml.jackson.core.type.TypeReference<List<ServiceDefinition>>() {
            });
            seeded.forEach(registry::register);
        }
    }
}
