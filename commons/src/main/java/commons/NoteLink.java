package commons;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class NoteLink {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @JsonProperty("source_note_id")
    private Long sourceNoteId;
    @JsonProperty("target_note_id")
    private Long targetNoteId;

    public NoteLink() {
    }

    public NoteLink(Long originalNoteId, Long linkedNoteId) {
        this.sourceNoteId = originalNoteId;
        this.targetNoteId = linkedNoteId;
    }
}
