package commons;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("note_id")
    private Long noteId;

    public Tag(){

    }

    public Tag(String name, Long noteId) {
        this.name = name;
        this.noteId = noteId;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getNoteId() {
        return noteId;
    }

    /**
     * setter made for testing so far
     * @param id the new id
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * the equals method, 2 tags should be distinguished by the combination
     * of their id and noteId
     * @param o the other object
     * @return whether they are equal or not
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return getId() == tag.getId() && getNoteId() == tag.getNoteId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getNoteId());
    }

    @Override
    public String toString() {
        return name;
    }
}
