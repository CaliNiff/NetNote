package server.api;

import commons.EmbeddedFile;
import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.INoteCollectionRepository;
import server.database.INoteRepository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final INoteRepository repo;
    private final INoteCollectionRepository colRepo;

    public NoteController(INoteRepository repo, INoteCollectionRepository collectionRepository) {
        this.repo = repo;
        this.colRepo = collectionRepository;
    }

    @GetMapping("/summaries")
    public List<NoteSummary> getAllNoteSummaries() {
        return repo.findAll().stream()
                .map(n -> (new NoteSummary(n)))
                .toList();
    }

    @GetMapping("/{id}")
    public Note getNoteById(@PathVariable long id){
        return repo.findById(id).orElse(null);
    }

    /**
     * Creates a new note and associates it with an existing collection.
     * The `collectionId` is verified on the server to ensure the associated collection exists.
     * This prevents errors and ensures data integrity, as the server handles the responsibility
     * of validating and managing the relationship between notes and collections.
     *
     * @param note the note to be created
     * @param collectionId the ID of the collection to associate the note with
     * @return the created note
     * @throws RuntimeException if the collection with the specified ID does not exist
     */
    @PostMapping("/{collectionId}")
    public ResponseEntity<Note> createNote(@RequestBody Note note, @PathVariable long collectionId) {
        if (!colRepo.existsById(collectionId)) {
            return ResponseEntity.notFound().build();
        }
        NoteCollection col = colRepo.findById(collectionId).orElse(null);
        note.setNoteCollection(col);
        Note savedNote = repo.save(note);
        return ResponseEntity.created(null).body(savedNote);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNoteById(@PathVariable long id, @RequestBody Note updatedNote){
        return repo.findById(id)
                .map(existingNote -> {
                    existingNote.setTitle(updatedNote.getTitle());
                    existingNote.setContent(updatedNote.getContent());
                    Note savedNote = repo.save(existingNote);
                    return ResponseEntity.ok(savedNote);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNoteById(@PathVariable long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.ok("Note with id: " + id + " was deleted");
    }

    @GetMapping("/collectionExists/{collectionId}")
    public boolean collectionExists(@PathVariable long collectionId) {
        return colRepo.existsById(collectionId);
    }

    @GetMapping("/titles_and_ids/{collectionId}")
    public ResponseEntity<List<NoteSummary>> getNoteSummaries(@PathVariable long collectionId) {
        List<NoteSummary> summaries = repo.getNoteSummariesOfCollection(collectionId);
        if (summaries.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(summaries);
    }

    @PutMapping("/{id}/title")
    public ResponseEntity<Note> updateNoteTitleById(@PathVariable long id, @RequestBody String updatedTitle) {
        return repo.findById(id)
                .map(existingNote -> {
                    existingNote.setTitle(updatedTitle);
                    Note savedNote = repo.save(existingNote);
                    return ResponseEntity.ok(savedNote);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("{noteId}/files")
    public ResponseEntity<Note> uploadFile(@RequestBody EmbeddedFile file, @PathVariable long noteId) {
        Optional <Note> myNote = repo.findById(noteId);
        if(myNote.isEmpty()) return ResponseEntity.notFound().build();

        Note note = myNote.get();

        String directory = "files/notes/" + noteId + "/";
        File path = new File(directory);
        if(!path.exists())
            path.mkdirs();

        String fileName = String.valueOf(file.getId());

        Path filePath = Paths.get(directory + fileName);
        try {
            Files.write(filePath, file.getContent());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        note.getAttachedFiles().add(file.getId());
        return ResponseEntity.ok(repo.save(note));
    }

    @DeleteMapping("{noteId}/files/{fileID}")
    public ResponseEntity<Note> uploadFile(@PathVariable long noteId, @PathVariable long fileID) {
        Optional <Note> myNote = repo.findById(noteId);
        if (myNote.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Note note = myNote.get();
        note.removeFile(fileID);
        Path filePath = Paths.get("/files/notes/" + noteId + "/" + fileID);
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Update the note
        return ResponseEntity.ok(repo.save(note));
    }
}
