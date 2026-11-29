import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;

public class Upcoming {
    public static ArrayList<Assignment> nextWeek(ArrayList<Assignment> assignments,ZonedDateTime now) {
        //sorts the assignments by deadline and returns the ones that are due in the next week
        ArrayList<Assignment> upcoming = new ArrayList<>();
        ZonedDateTime end = now.plusDays(7);
        for (Assignment assignment : assignments) {
            ZonedDateTime due = assignment.getDeadline();
            if (!due.isBefore(now) && due.isBefore(end)) {
                upcoming.add(assignment);
            }
        }
        upcoming.sort(Comparator.comparing(Assignment::getDeadline));
        return upcoming;
    }
}