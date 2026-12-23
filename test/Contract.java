import com.emailingunlimited.ApiException;
import com.emailingunlimited.Client;
import java.util.List;
import java.util.Map;

class Contract {
    public static void main(String[] args) {
        var client = new Client("sk_test_example", "http://127.0.0.1:18444");
        var results = client.contacts().upsertMany(List.of(
            Map.of("email", "retry@example.org", "idempotency_key", "job-1",
                   "properties", properties()),
            Map.of("email", "second@example.org")));
        if (!results.stream().map(n -> n.get("id").asText()).toList().equals(List.of("ct_retry", "ct_second")))
            throw new AssertionError("Wrong bulk result");
        if (!results.get(0).path("properties").path("is_vip").isBoolean()
                || results.get(0).path("properties").path("is_vip").asBoolean())
            throw new AssertionError("Wrong properties");
        int count = 0;
        for (var row : client.contacts().each(Map.of("tag", "trial & vip", "limit", 1))) {
            if (!row.get("id").asText().equals("ct_1")) throw new AssertionError("Wrong row");
            count++;
        }
        if (count != 1) throw new AssertionError("Unexpected row count");
        if (!client.call("campaigns.get", Map.of("id", "cmp_42")).get("id").asText().equals("cmp_42"))
            throw new AssertionError("Wrong path ID");
        try {
            client.contacts().upsert(Map.of("email", "invalid"));
            throw new AssertionError("Expected a validation error");
        } catch (ApiException e) {
            if (e.status != 422 || !e.code.equals("validation_failed") || e.idempotencyKey == null) throw e;
        }
        try {
            client.contacts().upsert(Map.of("email", "legacy@example.org", "properties", Map.of("plan", "trial")));
            throw new AssertionError("Expected an unsupported properties error");
        } catch (ApiException e) {
            if (!e.code.equals("missing_properties") || e.idempotencyKey == null) throw e;
        }
    }

    static Map<String, Object> properties() {
        var values = new java.util.HashMap<String, Object>();
        values.put("plan", null);
        values.put("is_vip", false);
        values.put("interests", List.of("art", "music"));
        values.put("profile", Map.of("count", 0));
        return values;
    }
}
