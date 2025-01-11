package commons;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
public class Tag {
    @Id
    @JsonProperty("name")
    private String name;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "note_id")
    private Note note;

    public Tag(){

    }
}
