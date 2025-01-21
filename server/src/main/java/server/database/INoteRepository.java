package server.database;

import commons.Note;
import commons.NoteSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

//made with the help of generative AI
public interface INoteRepository extends JpaRepository<Note, Long> {
    @Query("SELECT new commons.NoteSummary(n.id, n.title) " +
            "FROM Note n " +
            "WHERE n.noteCollection.id = :collectionId")
    List<NoteSummary> getNoteSummariesOfCollection(@Param("collectionId") Long collectionId);
    @Query("SELECT t.name FROM Tag t WHERE t.noteId = :noteId")
    List<String> findTagsByNoteId(@Param("noteId") long noteId);
}