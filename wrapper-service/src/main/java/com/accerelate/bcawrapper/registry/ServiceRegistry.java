package com.accerelate.bcawrapper.registry;

import com.accerelate.bcawrapper.model.ServiceDefinition;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry of downstream services, keyed by tabId.
 * Services are added/updated/removed at runtime via the admin API - the
 * wrapper never needs a code change or restart to onboard a new tab/service.
 */
@Component
public class ServiceRegistry {

    private final ConcurrentHashMap<String, ServiceDefinition> definitions = new ConcurrentHashMap<>();

    public void register(ServiceDefinition definition) {
        definitions.put(definition.getTabId(), definition);
    }

    public boolean remove(String tabId) {
        return definitions.remove(tabId) != null;
    }

    public Optional<ServiceDefinition> get(String tabId) {
        return Optional.ofNullable(definitions.get(tabId));
    }

    public List<ServiceDefinition> list() {
        Collection<ServiceDefinition> values = definitions.values();
        return values.stream()
                .sorted(Comparator.comparingInt(ServiceDefinition::getOrder))
                .toList();
    }
}
