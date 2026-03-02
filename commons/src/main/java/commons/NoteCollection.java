package commons;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

@Entity
public class NoteCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private String collectionName;
    @JsonManagedReference
    @OneToMany(mappedBy = "noteCollection", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Note> notes;

    @SuppressWarnings("unused")
    public NoteCollection() {
        // for object mapper
    }

    public NoteCollection(String collectionName) {
        this.collectionName = collectionName;
        this.notes = new ArrayList<>();
    }

    public NoteCollection(String collectionName, List<Note> notes) {
        this.collectionName = collectionName;
        this.notes = notes;
    }

    public NoteCollection(String collectionName, long id){
        this.collectionName = collectionName;
        this.id = id;
        this.notes = new ArrayList<>();
    }

    public void setCollectionName(String collectionName){
        this.collectionName = collectionName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setNotes(List <Note> notes){
        this.notes = notes;
    }

    public List <Note> getNotes() {
        return notes;
    }

    public void setId(long id){
        this.id = id;
    }

    public long getId() {
        return id;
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
        return getCollectionName();
    }

    public Note getNoteById(long id) {
        return notes.stream()
                .filter(b -> b.getId() == id)
                .findFirst()
                .orElse(null);
    }
}
