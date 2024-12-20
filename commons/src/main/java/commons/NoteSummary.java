package commons;

//This class exists to avoid sending the content of the notes where only the title and id is requested
public class NoteSummary {
    private final long id;
    private final String title;

    /**
     * create an empty note summary with default values
     */
    public NoteSummary(){
        id = -1;
        title = "Unavailable";
    }

    /**
     * create a note summary with an id and title
     * @param id an id
     * @param title a title
     */
    public NoteSummary(long id, String title) {
        this.id = id;
        this.title = title;
    }

    /**
     * create a note summary using the contents of a note (i.e. id and title)
     * @param note the note in question
     */
    public NoteSummary(Note note) {
        this.id = note.getId();
        this.title = note.getTitle();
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
     * show the front end of a note summary (so the title)
     * @return the human-readable note summary
     */
    @Override
    public String toString() {
        return title;
    }
}

