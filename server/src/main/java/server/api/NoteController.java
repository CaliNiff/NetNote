package server.api;

import commons.Note;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteRepository repo;

    public NoteController(NoteRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/get/{id}")
    public Note getNoteById(@PathVariable long id){
        return repo.findById(id).orElse(null);
    }

    @PostMapping("/create")
    public Note createNote(@RequestBody Note note){
        return repo.save(note);
    }

    @PutMapping("/put/{id}")
    public Note updateNoteById(@PathVariable long id, @RequestBody Note updatedNote){
        Note existingNote = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found with id: " + id));

        existingNote.setTitle(updatedNote.getTitle());
        existingNote.setContent(updatedNote.getContent());

        return repo.save(existingNote);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteNoteById(@PathVariable long id){
        if (!repo.existsById(id)) {
            throw new RuntimeException("Note not found with id: " + id);
        }

        repo.deleteById(id);

        return "Note with id: " + id + " was deleted";
    }
}
