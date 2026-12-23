import com.emailingunlimited.Client;
import java.util.List;
import java.util.Map;

class Upsert {
    public static void main(String[] args) {
        var client = new Client();
        var contact = client.contacts().upsert(Map.of(
            "email", "robin@example.org",
            "first_name", "Robin",
            "tags", List.of("trial"),
            "properties", Map.of(
                "plan", "premium", "loyalty_points", 150,
                "is_vip", true, "renewal_date", "2027-12-01"
            )
        ));
        System.out.println(contact.get("id").asText());
    }
}
