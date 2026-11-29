import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
public class Calendar {
    public static String download() throws IOException, InterruptedException {
        String url = System.getenv("BRIGHTSPACE_CALENDAR_URL");
        //Checks if the url is valid
        if (url == null || url.isBlank()) {
            throw new IOException("Set BRIGHTSPACE_CALENDAR_URL to your calendar subscription link.");
        }
        URI uri = URI.create(url.trim().replaceFirst("^webcal://", "https://"));
        //changes webcal to https at the beginning of the url and checks if it is valid
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            throw new IOException("Use an HTTPS calendar subscription link.");
        }
        //creates a request to the url and sends it, returning the response body
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30)).GET().build();
        //sends the request to the url
        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        //checks if the request succeeds
        if (response.statusCode() != 200) {
            throw new IOException("Calendar download returned HTTP " + response.statusCode());
        }
        //returns the response
        return response.body();
    }
}