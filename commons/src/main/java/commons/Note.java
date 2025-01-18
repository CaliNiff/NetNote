package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

@Entity
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @JsonProperty("title")
    private String title;
    @JsonProperty("content")
    private String content;
    @JsonProperty("date")
    private Date date;
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "note_collection_id")
    private NoteCollection noteCollection;

    private List<String> tags;

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    // Contains our attached files
    @OneToMany(fetch = FetchType.EAGER, cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    private List<EmbeddedFile> attachedFiles;



    @SuppressWarnings("unused")
    public Note() {
        // for object mapper
    }

    public Note(String title, String content) {
        this.title = title;
        this.content = content;
        attachedFiles = new ArrayList<>();
        date = new Date();
    }
    public Note(String title, String content, Date date) {
        this.title = title;
        this.content = content;
        attachedFiles = new ArrayList<>();
        this.date = date;
    }



    public Note(String title, String content, NoteCollection noteCollection){
        this.title = title;
        this.content = content;
        this.noteCollection = noteCollection;
        attachedFiles = new ArrayList<>();
        date = new Date();
    }
    public Note(String title, String content, NoteCollection noteCollection, long id){
        this.title = title;
        this.content = content;
        this.noteCollection = noteCollection;
        this.id = id;
        attachedFiles = new ArrayList<>();
        date = new Date();
    }
    public Note(String title, String content, NoteCollection noteCollection, Date date){
        this.title = title;
        this.content = content;
        this.noteCollection = noteCollection;
        attachedFiles = new ArrayList<>();
        this.date = date;
    }


    //These next constructors are made solely for testing
    //Feel free to remove these comments if you ever use them anywhere else
    public Note(String title, String content, long id) {
        this.title = title;
        this.content = content;
        this.id = id;
        attachedFiles = new ArrayList<>();
        date = new Date();
    }

    public Note(long id){
        this.id = id;
        date = new Date();
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setId(long id){
        this.id = id;
    }

    public void setDate(Date date){
        this.date = date;
    }

    public Date getDate() {
        return date;
    }

    /**
     * set content without modifying the date it was added in
     * @param content the content
     */
    public void setContent(String content){
        this.content = content;
    }

    public String getContent() {
        return content; // To be changed and extended after Mees' branch is merged
    }


    public long getId() {
        return id;
    }

    public void setNoteCollection(NoteCollection noteCollection) {
        this.noteCollection = noteCollection;
    }

    // this function will always return null if used in the client use serverutils.getNoteCollectionByNoteId(long noteid)
    @Deprecated
    public NoteCollection getNoteCollection() {
        return this.noteCollection;
    }

    public List<EmbeddedFile> getAttachedFiles(){
        return attachedFiles;
    }

    public void removeFile(Long idFileToRemove) {
        for(EmbeddedFile file : attachedFiles){
            if(file.getId() == idFileToRemove){
                attachedFiles.remove(file);
                return;
            }
        }
    }

    /**
     * change content if this modification out-dates the last one
     * @param content the content in question
     * @param modifyDate the modification date
     */
    public void setContentWithPriority(String content, Date modifyDate){
        if (modifyDate.after(date)){
            this.content = content;
            date = modifyDate;
        }
    }

    /**
     * set the content, remembering the date it was set in
     * used mainly for tests
     * @param content the content to add
     */
    public void setContentWithTimestamp(String content){
        this.content = content;
        this.date = new Date();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        return getId() == note.getId();
    }

    @Override
    public int hashCode() {
        return (int)(id % 1000000007);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
