package server.api;

import commons.EmbeddedFile;
import commons.Note;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.INoteRepository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final INoteRepository repo;

    public FileController(INoteRepository repo) {
        this.repo = repo;
    }

    @PostMapping("/upload/{noteId}/{name}/{extension}")
    public ResponseEntity<Note> uploadFile(@RequestBody byte[] file, @PathVariable long noteId,
                                           @PathVariable String name, @PathVariable String extension) {
        Optional<Note> myNote = repo.findById(noteId);
        if(myNote.isEmpty()) return ResponseEntity.notFound().build();

        Note note = myNote.get();

        String directory = "src/main/resources/static/files/" + noteId + "/";
        File path = new File(directory);
        if(!path.exists())
            //noinspection ResultOfMethodCallIgnored
            path.mkdirs();

        EmbeddedFile correspondingEmbeddedFile = new EmbeddedFile(name, extension);
        note.getAttachedFiles().add(correspondingEmbeddedFile);
        repo.save(note);
        correspondingEmbeddedFile = note.getAttachedFiles().getLast();
        Path filePath = Paths.get(directory + correspondingEmbeddedFile.getId());
        try {
            Files.write(filePath, file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return ResponseEntity.ok(repo.save(note));
    }

    @DeleteMapping("/delete/{noteId}/{fileID}")
    public ResponseEntity<Note> deleteFile(@PathVariable long noteId, @PathVariable long fileID) {
        Optional <Note> myNote = repo.findById(noteId);
        if (myNote.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Note note = myNote.get();
        Path filePath = Paths.get("src/main/resources/static/files/" + noteId + "/" + fileID);

        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        File directory = new File("src/main/resources/static/files/" + noteId);
        if(directory.list().length == 0){
            directory.delete();
        }

        note.removeFile(fileID);
        return ResponseEntity.ok(repo.save(note));
    }

    @GetMapping("/get/{noteId}/{fileID}")
    public ResponseEntity<byte[]> getFile(@PathVariable long noteId, @PathVariable long fileID) {
        Path filePath = Paths.get("src/main/resources/static/files/" + noteId + "/" + fileID);

        try {
            byte[] fileContent = Files.readAllBytes(filePath);
            return ResponseEntity.ok().body(fileContent);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping("/name/{noteID}/{fileID}")
    public ResponseEntity<Note> updateName(@PathVariable long noteID, @PathVariable long fileID,
                                           @RequestBody String newName) {
        Optional <Note> myNote = repo.findById(noteID);
        if (myNote.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Note note = myNote.get();
        for(EmbeddedFile file : note.getAttachedFiles()){
            if(file.getId() == fileID){
                file.setFileName(newName);
            }
        }
        return ResponseEntity.ok(repo.save(note));
    }

}
