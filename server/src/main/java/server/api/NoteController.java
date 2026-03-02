package server.api;

import commons.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.INoteCollectionRepository;
import server.database.INoteRepository;
import server.database.INoteLinkRepository;
import java.util.List;


@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final INoteRepository repo;
    private final INoteCollectionRepository colRepo;
    private final INoteLinkRepository linkRepo;

    public NoteController(INoteRepository repo,
                          INoteCollectionRepository collectionRepository,
                          INoteLinkRepository linkRepo) {
        this.repo = repo;
        this.colRepo = collectionRepository;
        this.linkRepo = linkRepo;
    }

    @GetMapping("/summaries")
    public List<NoteSummary> getAllNoteSummaries() {
        return repo.findAll().stream()
                .map(NoteSummary::new)
                .toList();
    }

    @GetMapping("/{id}")
    public Note getNoteById(@PathVariable long id){
        Note note = repo.findById(id).orElse(null);
        return note;
    }

    @GetMapping("/col/{id}")
    public NoteCollection getNoteCollectionByNoteId(@PathVariable long id){
        try {
            String collectionName = repo.findById(id).get().getNoteCollection().getCollectionName();
            return colRepo.findAllByCollectionName(collectionName).getFirst();
        } catch (Exception e) {
            return null;
        }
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
        NoteCollection coll = colRepo.findById(repo.getCollectionId(updatedNote.getId())).stream().toList().getFirst();
        linkRepo.updateNoteLinks(updatedNote,coll);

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
        if(linkRepo != null) updateLinks(id,updatedTitle);
        return repo.findById(id)
                .map(existingNote -> {
                    existingNote.setTitle(updatedTitle);
                    Note savedNote = repo.save(existingNote);
                    return ResponseEntity.ok(savedNote);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private void updateLinks(long noteId, String updatedTitle){
        String oldTitle = repo.findById(noteId).get().getTitle();
        List<Note> notes = repo.findAllById(linkRepo.findSourceNoteIdsByTargetNoteId(noteId));
        for (Note note : notes) {
            String content = note.getContent();
            String updatedContent = content.replace("[[" + oldTitle + "]]", "[[" + updatedTitle + "]]");
            note.setContent(updatedContent);
        }
        repo.saveAll(notes);
    }
}
