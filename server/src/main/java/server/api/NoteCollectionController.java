package server.api;

import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import commons.Tag;
import org.aspectj.weaver.ast.Not;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import server.database.INoteCollectionRepository;
import server.database.ITagRepository;

import java.util.List;

@RestController
@RequestMapping("/api/collection")
public class NoteCollectionController {

    private final INoteCollectionRepository repo;
    private final ITagRepository tagRepo;

    public NoteCollectionController(INoteCollectionRepository repo, ITagRepository tagRepo) {
        this.repo = repo;
        this.tagRepo = tagRepo;
    }

    @GetMapping()
    public List<NoteCollection> getAllCollections(){
        return repo.findAll();
    }


    @GetMapping("/{id}")
    public NoteCollection getNoteCollectionById(@PathVariable long id){
        return repo.findById(id).orElse(null);
    }

    @GetMapping("/search")
    public List<NoteCollection> getCollectionsByName(@RequestParam String query) {
        return repo.findAllByCollectionName(query);
    }

    @PutMapping("/{id}/{name}")
    public NoteCollection updateNoteCollectionName(@PathVariable long id, @PathVariable String name) {
        NoteCollection noteCollection = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("NoteCollection not found with id: " + id));
        noteCollection.setCollectionName(name);
        return repo.save(noteCollection);
    }



    /**
     * Create collection makes a collection using the name.
     * Only the collection name is passed here because the collection's items
     * or other properties are expected to be added/updated separately after creation.
     * This simplifies the API and ensures that creating a collection is a distinct operation.
     * - jerzy
     * @return long the new collection id
     */
    @PostMapping("/{collectionName}")
    public long createNoteCollection(@PathVariable String collectionName) {
        return repo.save(new NoteCollection(collectionName)).getId();
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteCollection> updateNoteCollectionById(@PathVariable long id,
                                                                   @RequestBody NoteCollection updatedNoteCollection){
        return repo.findById(id)
                .map(existingNoteCollection -> {
                    existingNoteCollection.setCollectionName(updatedNoteCollection.getCollectionName());
                    existingNoteCollection.setNotes(updatedNoteCollection.getNotes());
                    NoteCollection savedCollection = repo.save(existingNoteCollection);
                    return ResponseEntity.ok(savedCollection);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    //TODO add a is empty check for the collection!
    @DeleteMapping("/{id}")
    public String deleteNoteCollectionById(@PathVariable long id){
        if (!repo.existsById(id)) {
            throw new RuntimeException("Note Collection with id " + id + " not found");
        }
        repo.deleteById(id);
        return "Note Collection with id " + id + " deleted";
    }
}
