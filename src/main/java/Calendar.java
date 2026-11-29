import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Scanner;
public class Calendar {
    public static String download() throws IOException, InterruptedException {
        String url = getCalendarUrl();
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
    private static String getCalendarUrl() throws IOException {
        // Use the link from the terminal if one is set.
        String url = System.getenv("BRIGHTSPACE_CALENDAR_URL");
        if (url != null && !url.isBlank()) {
            return url.trim();
        }
        // Check for a link saved during an earlier run.
        Path file = Path.of("config.properties");
        Properties config = new Properties();

        if (Files.exists(file)) {
            try (var reader = Files.newBufferedReader(file)) {
                config.load(reader);
            }

            url = config.getProperty("calendar.url");
            if (url != null && !url.isBlank()) {
                return url.trim();
            }
        }
        // Ask for a link if we haven't found one.
        System.out.println("First-time setup: paste your Brightspace calendar subscription link.");
        System.out.println("It will be saved on this computer for future runs.");
        System.out.print("Calendar link: ");
        System.out.flush();

        Scanner input = new Scanner(System.in);
        if (!input.hasNextLine()) {
            throw new IOException("Run the tracker in a terminal to enter your calendar link.");
        }
        // Convert webcal links to HTTPS and check the URL format.
        url = input.nextLine().trim().replaceFirst("^webcal://", "https://");
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new IOException("That link looks invalid. Run again and paste the full link.");
        }

        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            throw new IOException("Use the HTTPS or webcal link from your Brightspace calendar.");
        }
        // Save the link so the user only has to enter it once.
        config.setProperty("calendar.url", url);
        try (var writer = Files.newBufferedWriter(file)) {
            config.store(writer, "Brightspace tracker settings");
        }
        return url;
    }
}