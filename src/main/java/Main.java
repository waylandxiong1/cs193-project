import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        try {
            run(args);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Calendar download interrupted.");
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Could not read the calendar. Check your .ics file or subscription link.");
            System.exit(1);
        }
    }

    private static void run(String[] args) throws Exception {
        // Read from Brightspace or from a local calendar file.
        String text;
        if (args.length == 0) {
            text = Calendar.download();
        } else if (args.length == 1) {
            text = Files.readString(Path.of(args[0]));
        } else {
            throw new IllegalArgumentException("Expected at most one calendar file.");
        }

        // A login page or an invalid file can also contain text.
        if (!text.stripLeading().startsWith("BEGIN:VCALENDAR")) {
            throw new IllegalArgumentException("Expected a calendar file.");
        }

        ZonedDateTime now = ZonedDateTime.now();
        ArrayList<Assignment> assignments = AssignmentReader.read(text, now.getZone());
        ArrayList<Assignment> upcoming = Upcoming.nextWeek(assignments, now);

        System.out.println("Brightspace deadlines for the next 7 days");
        if (upcoming.isEmpty()) {
            System.out.println("No matching deadlines found.");
            return;
        }

        // Print one line per assignment, earliest first.
        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE, MMM d  h:mm a z");
        for (Assignment assignment : upcoming) {
            String course = assignment.getCourse();
            if (course.isBlank()) {
                course = "Course unspecified";
            }

            System.out.printf("%s | %s | %s%n",
                    assignment.getDeadline().format(format),
                    course,
                    assignment.getTitle());
        }
    }
}