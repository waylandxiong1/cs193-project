import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.time.LocalDate;
public class Main {
    public static void main(String[] args) {
        //glorified try catch statement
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
        printAgenda(upcoming, now.toLocalDate());
    }
    private static void printAgenda(ArrayList<Assignment> upcoming, LocalDate today) {
        System.out.println("BRIGHTSPACE | Next 7 days");

        if (upcoming.isEmpty()) {
            System.out.println("No matching deadlines found.");
            return;
        }

        DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("EEEE, MMM d");
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("h:mm a");
        LocalDate previousDay = null;

        for (Assignment assignment : upcoming) {
            ZonedDateTime deadline = assignment.getDeadline();
            LocalDate day = deadline.toLocalDate();
            //Checks day of assignment and formats it accordingly.
            if (!day.equals(previousDay)) {
                String heading = day.format(dayFormat);

                if (day.equals(today)) {
                    heading += " (Today)";
                } else if (day.equals(today.plusDays(1))) {
                    heading += " (Tomorrow)";
                }

                System.out.println();
                System.out.println(heading);
                System.out.println("-".repeat(heading.length()));
                previousDay = day;
            }

            String course = assignment.getCourse();
            String time = deadline.format(timeFormat);
            String title = assignment.getTitle();

            if (course.isBlank()) {
                System.out.printf("  %8s | %s%n", time, title);
            } else {
                System.out.printf("  %8s | %s | %s%n", time, course, title);
            }
        }
    }
}