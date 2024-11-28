package server.api;

import commons.Note;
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
    @GetMapping("/title_and_id")
    public List<NoteSummary> getAllNoteTitleAndID(){
        return repo.findAll().stream()
                .map(note -> new NoteSummary(note.getId(), note.getTitle()))
                .collect(Collectors.toList());
    }
    //This class exists to avoid sending the content of the notes where only the title and id is requested
    public static class NoteSummary {
        private long id;
        private String title;
        public NoteSummary(long id, String title) {
            this.id = id;
            this.title = title;
        }
        public long getId() {return id;}
        public void setId(long id) {this.id = id;}
        public String getTitle() {return title;}
        public void setTitle(String title) {this.title = title;}
    }

}
