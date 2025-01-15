package commons;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

//This class exists to avoid sending the content of the notes where only the title and id is requested
public class NoteSummary {
    private final long id;
    private final String title;
    private List<Range> highlightPointsTitle;
    private List<Range> highlightPointsContent;
    /**
     * create an empty note summary with default values
     */
    public NoteSummary(){
        id = -1;
        title = null;
        highlightPointsContent = new ArrayList<>();
        highlightPointsTitle = new ArrayList<>();
    }

    /**
     * create a note summary with an id and title
     * @param id an id
     * @param title a title
     */
    public NoteSummary(long id, String title) {
        this.id = id;
        this.title = title;
        highlightPointsContent = new ArrayList<>();
        highlightPointsTitle = new ArrayList<>();
    }

    public NoteSummary(long id){
        this.id = id;
        this.title = "";
        this.highlightPointsTitle = new ArrayList<>();
        this.highlightPointsContent = new ArrayList<>();
    }

    public NoteSummary(String title, long id,List<Range> highlightPointsTitle, 
                       List<Range> highlightPointsContent) {
        this.highlightPointsContent = highlightPointsContent;
        this.highlightPointsTitle = highlightPointsTitle;
        this.title = title;
        this.id = id;
    }

    public NoteSummary(List<Range> highlightPointsTitle, List<Range> highlightPointsContent) {
        id = -1;
        title = "Unavailable";
        this.highlightPointsTitle = highlightPointsTitle;
        this.highlightPointsContent = highlightPointsContent;
    }

    /**
     * create a note summary using the contents of a note (i.e. id and title)
     * @param note the note in question
     */
    public NoteSummary(Note note) {
        this.id = note.getId();
        this.title = note.getTitle();
        highlightPointsContent = new ArrayList<>();
        highlightPointsTitle = new ArrayList<>();
    }


    public NoteSummary(Note note, List<Range> highlightPointsTitle, 
                       List<Range> highlightPointsContent) {
        this.id = note.getId();
        this.title = note.getTitle();
        this.highlightPointsContent = highlightPointsContent;
        this.highlightPointsTitle = highlightPointsTitle;
    }

    /**
     * get the note's id
     * @return the note's id
     */
    public long getId() {return id;}

    /**
     * get the note's title
     * @return the note's title
     */
    public String getTitle() {return title;}

    /**
     * get the list of points to be highlighted
     * @return the list
     */
    public List<Range> getHighlightPointsContent(){
        return highlightPointsContent;
    }

    public List<Range> getHighlightPointsTitle() {
        return highlightPointsTitle;
    }

    /**
     * show the front end of a note summary (so the title)
     * @return the human-readable note summary
     */
    @Override
    public String toString() {
        return title;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NoteSummary that = (NoteSummary) o;
        return getId() == that.getId() && Objects.equals(getTitle(), that.getTitle());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getTitle());
    }
}

