package commons;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.Objects;

public class Tag {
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return Objects.equals(name, tag.name) && Objects.equals(noteId, tag.noteId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, noteId);
    }

    @Override
    public String toString() {
        return name;
    }
}
