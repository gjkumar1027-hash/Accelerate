package com.accerelate.bcawrapper.service;

import com.accerelate.bcawrapper.model.ServiceDefinition;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * Calls a downstream service purely from its ServiceDefinition - path, method
 * and request body are all data-driven, so wiring up a new service never
 * touches this class.
 */
@Component
public class DynamicServiceClient {

    private final RestTemplate restTemplate;

    public DynamicServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> fetch(ServiceDefinition definition, Map<String, String> requestParams) {
        String path = substitute(definition.getPathTemplate(), requestParams);
        String url = UriComponentsBuilder.fromHttpUrl(definition.getBaseUrl() + path).toUriString();

        HttpMethod method = HttpMethod.valueOf(definition.getMethod().toUpperCase());

        if (method == HttpMethod.GET) {
            return restTemplate.getForObject(url, Map.class);
        }

        String body = substitute(definition.getRequestBodyTemplate(), requestParams);
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        return restTemplate.exchange(url, method, entity, Map.class).getBody();
    }

    private String substitute(String template, Map<String, String> params) {
        if (template == null) {
            return null;
        }
        String result = template;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }
}
