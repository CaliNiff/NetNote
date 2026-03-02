package server.database;

import commons.Note;
import commons.NoteCollection;
import commons.NoteLink;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.ArrayList;
import java.util.List;


public interface INoteLinkRepository extends JpaRepository<NoteLink, Long> {
    @Transactional
    @Modifying
    @Query("DELETE FROM NoteLink WHERE sourceNoteId = :noteId")
    void removeAllByNoteId(long noteId);

    @Transactional
    default void updateNoteLinks(Note updatedNote, NoteCollection collection){
        List<NoteLink> links = new ArrayList<>();
        for(String link : updatedNote.getNoteLinks()){
            List<Note> matchedNotes = collection.getNotes().stream()
                    .filter(note -> note.getTitle().equals(link))
                    .toList();
            if(!matchedNotes.isEmpty()){
                links.add(new NoteLink(updatedNote.getId(),matchedNotes.getFirst().getId()));
            }
        }
        removeAllByNoteId(updatedNote.getId());
        this.saveAll(links);
    }

    @Query("SELECT nl.sourceNoteId FROM NoteLink nl WHERE nl.targetNoteId = :targetNoteId")
    List<Long> findSourceNoteIdsByTargetNoteId(@Param("targetNoteId") Long targetNoteId);
}
