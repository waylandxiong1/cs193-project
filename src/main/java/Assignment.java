import java.time.ZonedDateTime;
public class Assignment {
    private String title;
    private String course;
    private ZonedDateTime deadline;
    private String link;

    public Assignment(String title, String course,
                      ZonedDateTime deadline, String link) {
        this.title = title;
        this.course = course;
        this.deadline = deadline;
        this.link = link;
    }

    public String getTitle() {
        return title;
    }

    public String getCourse() {
        return course;
    }

    public ZonedDateTime getDeadline() {
        return deadline;
    }

    public String getLink() {
        return link;
    }
}