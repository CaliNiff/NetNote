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
    }

    public Note(String title, String content, NoteCollection noteCollection){
        this.title = title;
        this.content = content;
        this.noteCollection = noteCollection;
        attachedFiles = new ArrayList<>();
    }


    //These next constructors are made solely for testing
    //Feel free to remove these comments if you ever use them anywhere else
    public Note(String title, String content, long id) {
        this.title = title;
        this.content = content;
        this.id = id;
        attachedFiles = new ArrayList<>();
    }

    public Note(long id){
        this.id = id;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setContent(String content){
        this.content = content;
    }

    public String getContent() {
        return content; // To be changed and extended after Mees' branch is merged
    }

    public void setId(long id){
        this.id = id;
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

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
