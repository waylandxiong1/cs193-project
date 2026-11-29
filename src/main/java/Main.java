import java.time.ZonedDateTime;
public class Main {
    public static void main(String[] args) {
        Assignment assignment = new Assignment("Homework 11",
            "CS 180",
            ZonedDateTime.parse("2026-12-01T23:59:00-05:00[America/Indiana/Indianapolis]"),
            "https://purdue.brightspace.com"
        );
        System.out.println(assignment.getTitle());
        System.out.println(assignment.getCourse());
        System.out.println(assignment.getDeadline());
        System.out.println(assignment.getLink());
    }
}