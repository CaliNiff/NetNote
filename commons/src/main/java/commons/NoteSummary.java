package commons;

import java.util.ArrayList;
import java.util.List;

//This class exists to avoid sending the content of the notes where only the title and id is requested
public class NoteSummary {
    private final long id;
    private final String title;
    private List<Integer> highLightPointsTitle;
    private List<Integer> highlightPointsContent;
    /**
     * create an empty note summary with default values
     */
    public NoteSummary(){
        id = -1;
        title = "Unavailable";
        highlightPointsContent = new ArrayList<>();
        highLightPointsTitle = new ArrayList<>();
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
        highLightPointsTitle = new ArrayList<>();
    }


    public NoteSummary(String title, long id,List<Integer> highlightPointsTitle, List<Integer> highlightPointsContent) {
        this.highlightPointsContent = highlightPointsContent;
        this.highLightPointsTitle = highlightPointsTitle;
        this.title = title;
        this.id = id;
    }

    public NoteSummary(List<Integer> highlightPointsTitle, List<Integer> highlightPointsContent) {
        id = -1;
        title = "Unavailable";
        this.highLightPointsTitle = highlightPointsTitle;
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
        highLightPointsTitle = new ArrayList<>();
    }


    public NoteSummary(Note note, List<Integer> highlightPointsTitle, List<Integer> highlightPointsContent) {
        this.id = note.getId();
        this.title = note.getTitle();
        this.highlightPointsContent = highlightPointsContent;
        this.highLightPointsTitle = highlightPointsTitle;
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
    public List<Integer> getHighlightPointsContent(){
        return highlightPointsContent;
    }

    public List<Integer> getHighLightPointsTitle() {
        return highLightPointsTitle;
    }

    /**
     * show the front end of a note summary (so the title)
     * @return the human-readable note summary
     */
    @Override
    public String toString() {
        return title;
    }
}

