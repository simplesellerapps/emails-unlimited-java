package com.emailingunlimited;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Contacts {
    private final Client client;
    Contacts(Client client) { this.client = client; }

    public JsonNode upsert(Map<String, ?> input) {
        var fields = new LinkedHashMap<>(input);
        var key = fields.remove("idempotency_key");
        return client.call("contacts.create", fields, key == null ? null : key.toString());
    }

    public List<JsonNode> upsertMany(Iterable<? extends Map<String, ?>> inputs) {
        var results = new ArrayList<JsonNode>();
        for (var input : inputs) results.add(upsert(input));
        return results;
    }

    private static int number(Map<String, ?> input, String name, int fallback, int max) {
        if (!input.containsKey(name)) return fallback;
        if (!(input.get(name) instanceof Integer value) || value < 1 || value > max) {
            throw new IllegalArgumentException("Invalid " + name);
        }
        return value;
    }

    public JsonNode list(Map<String, ?> filters) {
        number(filters, "page", 1, 1_000_000);
        number(filters, "limit", 50, 250);
        JsonNode rows = client.call("contacts.list", filters);
        if (!rows.isArray()) throw new ApiException(200, "invalid_response", null, null, null, null);
        return rows;
    }

    public Iterable<JsonNode> each(Map<String, ?> filters) {
        int limit = number(filters, "limit", 50, 250);
        return () -> new Iterator<>() {
            final Map<String, Object> query = new LinkedHashMap<>(filters);
            int page = number(filters, "page", 1, 1_000_000);
            Iterator<JsonNode> current = Collections.emptyIterator();
            boolean more = true;

            public boolean hasNext() {
                if (!current.hasNext() && more) {
                    query.put("page", page++);
                    var rows = list(query);
                    current = rows.iterator();
                    more = rows.size() == limit;
                }
                return current.hasNext();
            }

            public JsonNode next() {
                if (!hasNext()) throw new java.util.NoSuchElementException();
                return current.next();
            }
        };
    }
}
