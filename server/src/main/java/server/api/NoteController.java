package server.api;

import commons.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.INoteCollectionRepository;
import server.database.INoteRepository;
import server.database.ITagRepository;


import java.util.List;


@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final INoteRepository repo;
    private final INoteCollectionRepository colRepo;
    private final ITagRepository tagRepo;

    public NoteController(INoteRepository repo, INoteCollectionRepository collectionRepository,
                          ITagRepository tagRepo) {
        this.repo = repo;
        this.colRepo = collectionRepository;
        this.tagRepo = tagRepo;
    }

    @GetMapping("/summaries")
    public List<NoteSummary> getAllNoteSummaries() {
        return repo.findAll().stream()
                .map(NoteSummary::new)
                .toList();
    }

    @GetMapping("/{id}")
    public Note getNoteById(@PathVariable long id){
        return repo.findById(id).orElse(null);
    }

    @GetMapping("/col/{id}")
    public NoteCollection getNoteCollectionByNoteId(@PathVariable long id){
        String collectionName = repo.findById(id).get().getNoteCollection().getCollectionName();
        return colRepo.findAllByCollectionName(collectionName).getFirst();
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

    @PutMapping("/{noteId}/changeCollection")
    public ResponseEntity<Note> updateNoteCollection(@PathVariable long noteId, @RequestBody long collectionId) {
        if (!colRepo.existsById(collectionId) || !repo.existsById(noteId)) {
            return ResponseEntity.notFound().build();
        }
        return repo.findById(noteId)
                .map(existingNote -> {
                    existingNote.setNoteCollection(colRepo.getReferenceById(collectionId));
                    Note savedNote = repo.save(existingNote);
                    return ResponseEntity.ok(savedNote);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNoteById(@PathVariable long id, @RequestBody Note updatedNote){
        if(tagRepo != null){
            var tags = tagRepo.findAll();
            tags = tags.stream().filter(tag -> tag.getNoteId() == updatedNote.getId()).toList();
            tagRepo.deleteAll(tags);
            if(updatedNote.getTags() != null){
                for(String tag : updatedNote.getTags()){
                    tagRepo.save(new Tag(tag, updatedNote.getId()));
                }
            }
        }



        return repo.findById(id)
                .map(existingNote -> {
                    existingNote.setTitle(updatedNote.getTitle());
                    existingNote.setContent(updatedNote.getContent());
                    existingNote.setDate(updatedNote.getDate());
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
}
