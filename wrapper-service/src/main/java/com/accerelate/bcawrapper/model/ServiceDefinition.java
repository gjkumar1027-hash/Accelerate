package com.accerelate.bcawrapper.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Describes one downstream data-source service that backs a single BCA tab.
 * New services are onboarded by adding/POSTing one of these - no wrapper code changes needed.
 */
public class ServiceDefinition {

    private String tabId;
    private String label;
    private String serviceName;
    private String baseUrl;
    private String pathTemplate;
    private String method = "GET";
    private String requestBodyTemplate;
    private Map<String, String> responseMapping = new LinkedHashMap<>();
    private int order;

    public ServiceDefinition() {
    }

    public String getTabId() {
        return tabId;
    }

    public void setTabId(String tabId) {
        this.tabId = tabId;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getPathTemplate() {
        return pathTemplate;
    }

    public void setPathTemplate(String pathTemplate) {
        this.pathTemplate = pathTemplate;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getRequestBodyTemplate() {
        return requestBodyTemplate;
    }

    public void setRequestBodyTemplate(String requestBodyTemplate) {
        this.requestBodyTemplate = requestBodyTemplate;
    }

    public Map<String, String> getResponseMapping() {
        return responseMapping;
    }

    public void setResponseMapping(Map<String, String> responseMapping) {
        this.responseMapping = responseMapping;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }
}
