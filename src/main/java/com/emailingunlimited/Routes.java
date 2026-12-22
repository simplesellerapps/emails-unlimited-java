// Generated from the Emailing Unlimited OpenAPI document.
package com.emailingunlimited;

import java.util.Map;

record Routes(String method, String path) {
    static final String VERSION = "2026-12-01";
    static final Map<String, Routes> ALL = Map.ofEntries(
        Map.entry("approvals.list", new Routes("GET", "/v1/approvals")),
        Map.entry("billing.estimate", new Routes("POST", "/v1/billing/estimate")),
        Map.entry("billing.overview", new Routes("GET", "/v1/billing/overview")),
        Map.entry("campaigns.confirm_send", new Routes("POST", "/v1/campaigns/{id}/confirm_send")),
        Map.entry("campaigns.create", new Routes("POST", "/v1/campaigns")),
        Map.entry("campaigns.get", new Routes("GET", "/v1/campaigns/{id}")),
        Map.entry("campaigns.list", new Routes("GET", "/v1/campaigns")),
        Map.entry("campaigns.pause", new Routes("POST", "/v1/campaigns/{id}/pause")),
        Map.entry("campaigns.prepare_send", new Routes("POST", "/v1/campaigns/{id}/prepare_send")),
        Map.entry("contacts.create", new Routes("POST", "/v1/contacts")),
        Map.entry("contacts.list", new Routes("GET", "/v1/contacts")),
        Map.entry("contacts.suppress", new Routes("POST", "/v1/suppressions")),
        Map.entry("domains.create", new Routes("POST", "/v1/domains")),
        Map.entry("domains.list", new Routes("GET", "/v1/domains")),
        Map.entry("flows.create", new Routes("POST", "/v1/flows")),
        Map.entry("flows.list", new Routes("GET", "/v1/flows")),
        Map.entry("flows.set_status", new Routes("POST", "/v1/flows/{id}/status")),
        Map.entry("forms.list", new Routes("GET", "/v1/forms")),
        Map.entry("lists.create", new Routes("POST", "/v1/lists")),
        Map.entry("lists.list", new Routes("GET", "/v1/lists")),
        Map.entry("messages.send", new Routes("POST", "/v1/messages")),
        Map.entry("reports.campaign", new Routes("GET", "/v1/reports/campaigns/{id}")),
        Map.entry("reports.overview", new Routes("GET", "/v1/reports/overview")),
        Map.entry("segments.evaluate", new Routes("POST", "/v1/segments/evaluate")),
        Map.entry("segments.generate", new Routes("POST", "/v1/segments/generate")),
        Map.entry("segments.list", new Routes("GET", "/v1/segments")),
        Map.entry("sentinel.status", new Routes("GET", "/v1/trust/sentinel")),
        Map.entry("suppressions.list", new Routes("GET", "/v1/suppressions")),
        Map.entry("templates.create", new Routes("POST", "/v1/templates")),
        Map.entry("templates.list", new Routes("GET", "/v1/templates")),
        Map.entry("webhooks.list", new Routes("GET", "/v1/webhooks"))
    );
}
