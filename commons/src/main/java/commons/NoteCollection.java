package commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

@Entity
public class NoteCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private String collectionName;
    private ArrayList<Note> notes;

    public NoteCollection(String collectionName, ArrayList<Note> notes) {
        this.collectionName = collectionName;
        this.notes = notes;
    }

    public void setCollectionName(String collectionName){
        this.collectionName = collectionName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setNotes(ArrayList <Note> notes){
        this.notes = notes;
    }

    public ArrayList <Note> getNotes() {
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
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
