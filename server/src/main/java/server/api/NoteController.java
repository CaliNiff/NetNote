package server.api;

import commons.Note;
import commons.NoteSummary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteRepository repo;

    public NoteController(NoteRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{id}")
    public Note getNoteById(@PathVariable long id){
        return repo.findById(id).orElse(null);
    }

    @PostMapping("")
    public Note createNote(@RequestBody Note note){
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
    @GetMapping("/titles_and_ids")
    public List<NoteSummary> getAllNoteTitleAndID(){
        return repo.findAll().stream()
                .map(note -> new NoteSummary(note.getId(), note.getTitle()))
                .collect(Collectors.toList());
    }


}
