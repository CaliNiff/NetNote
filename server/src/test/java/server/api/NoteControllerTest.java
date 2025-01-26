package server.api;

import commons.Note;
import commons.NoteSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import server.database.INoteCollectionRepository;
import server.database.INoteRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ExtendWith(MockitoExtension.class)
class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private INoteRepository noteRepository;

    @Mock
    private INoteCollectionRepository collectionRepository;

    @InjectMocks
    private NoteController noteController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(noteController).build();
    }

    @Test
    void testGetAllNoteSummaries() throws Exception {
        Note note1 = new Note("Note 1","Content 1");
        note1.setId(1L);

        Note note2 = new Note("Another Note","Content 2",2);

        when(noteRepository.findAll()).thenReturn(List.of(note1, note2));
        mockMvc.perform(get("/api/notes/summaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Note 1"))
                .andExpect(jsonPath("$[1].title").value("Another Note"));

        when(noteRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/notes/summaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void testGetNoteById() throws Exception {
        Note note = new Note();
        note.setId(1L);
        note.setTitle("Note 1");
        note.setContent("Content 1");

        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));

        mockMvc.perform(get("/api/notes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Note 1"));

        when(noteRepository.findById(1L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/notes/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void testCreateNote() throws Exception {
        Note note = new Note("New Note","New Note Content",1);

        when(collectionRepository.existsById(1L)).thenReturn(true);
        when(noteRepository.save(any(Note.class))).thenReturn(note);

        mockMvc.perform(post("/api/notes/1")
                        .contentType("application/json")
                        .content("{\"title\": \"New Note\", \"content\": \"New Note Content\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Note"));

        when(collectionRepository.existsById(1L)).thenReturn(false);
        mockMvc.perform(post("/api/notes/1")
                        .contentType("application/json")
                        .content("{\"title\": \"New Note\", \"content\": \"New Note Content\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteNoteById() throws Exception {
        when(noteRepository.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/notes/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Note with id: 1 was deleted"));

        verify(noteRepository, times(1)).deleteById(1L);
    }

    @Test
    void testCollectionExists() throws Exception {
        when(collectionRepository.existsById(1L)).thenReturn(true);

        mockMvc.perform(get("/api/notes/collectionExists/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testGetNoteSummaries() throws Exception {
        NoteSummary summary1 = new NoteSummary(1L, "Note 1");
        NoteSummary summary2 = new NoteSummary(2L, "Note 2");

        when(noteRepository.getNoteSummariesOfCollection(1L)).thenReturn(List.of(summary1, summary2));

        mockMvc.perform(get("/api/notes/titles_and_ids/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Note 1"))
                .andExpect(jsonPath("$[1].title").value("Note 2"));
    }

    @Test
    void testUpdateNoteTitleById() throws Exception {
        Note existingNote = new Note("Old Title","Old Content",1);

        Note updatedNote = new Note("Updated Title","Updated Content",1);

        when(noteRepository.findById(1L)).thenReturn(Optional.of(existingNote));
        when(noteRepository.save(any(Note.class))).thenReturn(updatedNote);

        mockMvc.perform(put("/api/notes/1/title")
                        .contentType("application/json")
                        .content("\"Updated Title\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @Test
    void testGetAllNoteSummaries_EmptyList() throws Exception {
        when(noteRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/notes/summaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void testCreateNote_InvalidCollection() throws Exception {
        when(collectionRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(post("/api/notes/99")
                        .contentType("application/json")
                        .content("{\"title\": \"New Note\", \"content\": \"Content for invalid collection\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteNonexistentNote() throws Exception {
        when(noteRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/notes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCollectionExists_False() throws Exception {
        when(collectionRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(get("/api/notes/collectionExists/99"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void testGetNoteSummaries_NoNotesInCollection() throws Exception {
        when(noteRepository.getNoteSummariesOfCollection(99L)).thenReturn(List.of());

        mockMvc.perform(get("/api/notes/titles_and_ids/99"))
                .andExpect(status().isNoContent());
    }
}
