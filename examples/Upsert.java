import com.emailingunlimited.Client;
import java.util.List;
import java.util.Map;

class Upsert {
    public static void main(String[] args) {
        var client = new Client();
        var contact = client.contacts().upsert(Map.of(
            "email", "robin@example.org",
            "first_name", "Robin",
            "tags", List.of("trial")
        ));
        System.out.println(contact.get("id").asText());
    }
}
