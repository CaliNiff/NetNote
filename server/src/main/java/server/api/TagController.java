package server.api;

import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.ITagRepository;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    @Autowired
    private ITagRepository repo;

    @PostMapping("")
    public ResponseEntity<Tag> addTag(@RequestBody Tag tag){
        return ResponseEntity.ok(repo.save(tag));
    }

    @DeleteMapping("")
    public ResponseEntity<Tag> removeTag(@RequestBody Tag tag) {
        List<Tag> tags = repo.findAll();
        tags = tags.stream().filter(foundTag -> foundTag.getName().equals(tag.getName()) &&
                foundTag.getNoteId() == tag.getNoteId()).toList();
        repo.delete(tags.getFirst());
        return ResponseEntity.ok(tag);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> removeAllTagsInNote(@PathVariable("id") Long noteId) {
        List<Tag> tags = repo.findAll();
        tags = tags.stream().filter(foundTag -> foundTag.getNoteId().equals(noteId)).toList();
        for(Tag tag : tags){
            repo.delete(tag);
        }
        return ResponseEntity.ok("Deleted successfully");
    }
}
