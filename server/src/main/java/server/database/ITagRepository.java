package server.database;

import commons.Note;
import commons.Tag;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.ArrayList;
import java.util.List;

public interface ITagRepository extends JpaRepository<Tag, String> {
    @Query("SELECT t.name FROM Tag t WHERE t.noteId = :noteId")
    List<String> findAllByNoteId(Long noteId);
    void deleteByNoteId(Long noteId);
    @Transactional
    default void saveTagsForNote(Note note){
        List<Tag> newTags = new ArrayList<>();
        for(String tag : note.getTags()){
            newTags.add(new Tag(tag, note.getId()));
        }
        this.saveAll(newTags);
    }
    @Transactional
    default void refreshNoteTags(Note note){
        deleteByNoteId(note.getId());
        saveTagsForNote(note);
    }
}
