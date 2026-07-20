package com.accerelate.bcawrapper.service;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Projects a raw downstream JSON body onto the frontend field names declared
 * in a ServiceDefinition's responseMapping. Backend paths support dot
 * notation (e.g. "data.riskGrade") so a new service's response shape never
 * requires a code change here - only a config entry.
 */
@Component
public class FieldMapper {

    public Map<String, Object> map(Map<String, Object> rawResponse, Map<String, String> responseMapping) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (rawResponse == null) {
            return result;
        }
        for (Map.Entry<String, String> mapping : responseMapping.entrySet()) {
            String frontendField = mapping.getKey();
            String backendPath = mapping.getValue();
            result.put(frontendField, resolvePath(rawResponse, backendPath));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private Object resolvePath(Map<String, Object> source, String dotPath) {
        String[] segments = dotPath.split("\\.");
        Object current = source;
        for (String segment : segments) {
            if (!(current instanceof Map)) {
                return null;
            }
            current = ((Map<String, Object>) current).get(segment);
        }
        return current;
    }
}
