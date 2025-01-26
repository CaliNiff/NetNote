package server.api;

import commons.EmbeddedFile;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import server.database.INoteRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.Optional;
import java.util.ArrayList;


import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FileControllerTest {

    @Mock
    private INoteRepository noteRepository;

    @InjectMocks
    private FileController fileController;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(fileController).build();
    }

    @Test
    void testUploadFile_NotFound() throws Exception {
        when(noteRepository.findById(1L)).thenReturn(Optional.empty());
        byte[] fileContent = "Test content".getBytes();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/files/upload/1/testFile/txt")
                        .content(fileContent)
                        .contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUploadFile_Success() throws Exception {
        Note note = new Note();
        note.setId(1L);
        note.setAttachedFiles(new LinkedList<>());

        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
        when(noteRepository.save(any(Note.class))).thenReturn(note);
        byte[] fileContent = "Test content".getBytes();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/files/upload/1/testFile/txt")
                        .content(fileContent)
                        .contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteFile_NotFound() throws Exception {
        when(noteRepository.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/files/delete/1/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteFile_Success() throws Exception {
        Note note = new Note();
        note.setId(1L);
        note.setAttachedFiles(new ArrayList<>()); // Initialize the attachedFiles list

        EmbeddedFile file = new EmbeddedFile("testFile", "txt");
        file.setId(2L);
        note.getAttachedFiles().add(file);

        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
        when(noteRepository.save(any(Note.class))).thenReturn(note);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/files/delete/1/2"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetFile_NotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/files/get/1/2"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetFile_Success() throws Exception {
        Path filePath = Path.of("src/main/resources/static/files/1/2");
        Files.createDirectories(filePath.getParent());
        Files.writeString(filePath, "Test content");

        mockMvc.perform(MockMvcRequestBuilders.get("/api/files/get/1/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("Test content"));

        // Clean up: Ensure the file and its parent directory are deleted
        deleteDirectoryRecursively(filePath.getParent()); // Delete the directory and all its contents
    }

    private void deleteDirectoryRecursively(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            try (var paths = Files.walk(path)) {
                paths.sorted((p1, p2) -> p2.compareTo(p1)) // Sort in reverse order to delete subdirectories first
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
            }
        } else {
            Files.deleteIfExists(path);
        }
    }


    @Test
    void testUpdateName_NotFound() throws Exception {
        when(noteRepository.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(MockMvcRequestBuilders.put("/api/files/name/1/2")
                        .content("New Name")
                        .contentType(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateName_Success() throws Exception {
        Note note = new Note();
        note.setId(1L);
        note.setAttachedFiles(new ArrayList<>()); // Initialize the attachedFiles list

        EmbeddedFile file = new EmbeddedFile("oldName", "txt");
        file.setId(2L);
        note.getAttachedFiles().add(file);

        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
        when(noteRepository.save(any(Note.class))).thenReturn(note);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/files/name/1/2")
                        .content("newName")
                        .contentType(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk());
    }
}
