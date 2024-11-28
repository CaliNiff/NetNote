package server.api;

import commons.NoteCollection;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import server.database.NoteRepository;

@RestController
@RequestMapping("/api/collection")
public class NoteCollectionController {
    private NoteRepository repo;

    public NoteCollectionController(NoteRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/get")
    public NoteCollection getAll(){
        // todo for now all the notes arnt in a collection!
        return new NoteCollection("Base collection", repo.findAll());
    }

    @GetMapping("/get/{query}")
    public NoteCollection getSearch(@PathVariable String query){
        System.out.println(query);
        return null;
    }
}
