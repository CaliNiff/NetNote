package server.database;

import commons.Note;
import commons.NoteSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface INoteRepository extends JpaRepository<Note, Long> {
    @Query("SELECT new commons.NoteSummary(n.id, n.title) " +
            "FROM Note n " +
            "WHERE n.noteCollection.id = :collectionID")
    List<NoteSummary> getNoteSummariesOfCollection(@Param("collectionId") Long collectionId);
    //made with the help of generative AI
}
