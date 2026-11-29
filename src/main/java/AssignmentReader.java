import java.io.StringReader;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Locale;

import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Component;
import net.fortuna.ical4j.model.DateTime;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;

public class AssignmentReader {
    public static ArrayList<Assignment> read(String text, ZoneId zone) throws Exception {
        Calendar calendar = new CalendarBuilder().build(new StringReader(text));
        //creates a calendar object from the text and reads it
        ArrayList<Assignment> assignments = new ArrayList<>();
        //stores the assignments in an arraylist
        for (Component component : calendar.getComponents(Component.VEVENT)) {
            //goes through each component in the calendar and checks if it is an assignment
            VEvent event = (VEvent) component;
            String title = value(event, "SUMMARY");
            //checks if the event is cancelled
            if (!title.toLowerCase(Locale.ROOT).contains(" - due") || "CANCELLED".equalsIgnoreCase(value(event, "STATUS"))) {
                continue;
            }
            //checks if the event has a date
            if (event.getStartDate() == null || !(event.getStartDate().getDate() instanceof DateTime)) {
                continue;
            }
            ZonedDateTime deadline = event.getStartDate().getDate().toInstant().atZone(zone);
            assignments.add(new Assignment(title,value(event, "CATEGORIES"),deadline,value(event, "URL")));
        }
        return assignments;
    }
    //returns the value of a property in an event
    private static String value(VEvent event, String name) {
        Property property = event.getProperty(name);

        if (property == null) {
            return "";
        }

        return property.getValue();
    }
}