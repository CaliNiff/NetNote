package server.api;

import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.INoteCollectionRepository;
import server.database.INoteRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final INoteRepository repo;
    private final INoteCollectionRepository colRepo;

    public NoteController(INoteRepository repo, INoteCollectionRepository collectionRepository) {
        this.repo = repo;
        this.colRepo = collectionRepository;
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
    public Note createNote(@RequestBody Note note, @PathVariable long collectionId){
        if(!colRepo.existsById(collectionId)) {
            throw new RuntimeException("NoteCollection not found with id: " + collectionId);
        }

        NoteCollection col = colRepo.findById(collectionId).orElse(null);
        note.setNoteCollection(col);
        return repo.save(note);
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
    public String deleteNoteById(@PathVariable long id){
        if (!repo.existsById(id)) {
            throw new RuntimeException("Note not found with id: " + id);
        }

        repo.deleteById(id);

        return "Note with id: " + id + " was deleted";
    }

    @GetMapping("/collectionExists/{collectionId}")
    public boolean collectionExists(@PathVariable long collectionId) {
        return colRepo.existsById(collectionId);
    }

    @GetMapping("/titles_and_ids")
    public List<NoteSummary> getAllNoteTitleAndID(){
        return repo.findAll().stream()
                .map(note -> new NoteSummary(note.getId(), note.getTitle()))
                .collect(Collectors.toList());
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
}
