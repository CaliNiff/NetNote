package server.database;

import commons.NoteCollection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface INoteCollectionRepository extends JpaRepository<NoteCollection, Long> {
    List<NoteCollection> findAllByCollectionName(String query);
}
