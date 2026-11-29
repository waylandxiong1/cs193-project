import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
public class Main {
    public static void main(String[] args) {
        String text;
        //gets the calendar feed 
        if (args.length == 0) {
            text = CalendarFeed.download();
        } else {
            text = Files.readString(Path.of(args[0]));
        }
        ZonedDateTime now = ZonedDateTime.now();

        ArrayList<Assignment> assignments = AssignmentReader.read(text, now.getZone());

        ArrayList<Assignment> upcoming = Upcoming.nextWeek(assignments, now);
        System.out.println("Brightspace deadlines for the next 7 days");
        if (upcoming.isEmpty()) {
            System.out.println("No matching deadlines found.");
        }
        //Prints out upcoming assignments in a formatted manner
        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE, MMM d  h:mm a z");

        for (Assignment assignment : upcoming) {
            String course = assignment.getCourse();
            if (course.isBlank()) {
                course = "Course unspecified";
            }
            System.out.printf("%s | %s | %s%n",assignment.getDeadline().format(format),course,assignment.getTitle());
        }
    }
}