package com.accerelate.bcawrapper.service;

import com.accerelate.bcawrapper.model.ServiceDefinition;
import com.accerelate.bcawrapper.registry.ServiceRegistry;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class BcaAggregatorService {

    private final ServiceRegistry registry;
    private final DynamicServiceClient client;
    private final FieldMapper fieldMapper;

    public BcaAggregatorService(ServiceRegistry registry, DynamicServiceClient client, FieldMapper fieldMapper) {
        this.registry = registry;
        this.client = client;
        this.fieldMapper = fieldMapper;
    }

    public Map<String, Object> fetchTabData(String tabId, String applicationId) {
        ServiceDefinition definition = registry.get(tabId)
                .orElseThrow(() -> new NoSuchElementException("No service registered for tab: " + tabId));

        Map<String, Object> rawResponse = client.fetch(definition, Map.of("applicationId", applicationId));
        return fieldMapper.map(rawResponse, definition.getResponseMapping());
    }
}
