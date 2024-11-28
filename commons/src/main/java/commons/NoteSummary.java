package commons;

//This class exists to avoid sending the content of the notes where only the title and id is requested
public class NoteSummary {
    private long id;
    private String title;
    public NoteSummary(long id, String title) {
        this.id = id;
        this.title = title;
    }
    public long getId() {return id;}
    public void setId(long id) {this.id = id;}
    public String getTitle() {return title;}
    public void setTitle(String title) {this.title = title;}
}

