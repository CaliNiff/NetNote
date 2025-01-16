package commons;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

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

    public String getName() {
        return name;
    }

    public Long getNoteId() {
        return noteId;
    }

    @Override
    public String toString() {
        return "Tag{" +
                "name='" + name + '\'' +
                ", noteId=" + noteId +
                '}';
    }
}
