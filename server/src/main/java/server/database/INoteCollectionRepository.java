package server.database;

import commons.NoteCollection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface INoteCollectionRepository extends JpaRepository<NoteCollection, Long> {
}
