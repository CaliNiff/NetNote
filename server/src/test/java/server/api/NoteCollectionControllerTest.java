package server.api;

import commons.NoteCollection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import server.database.INoteCollectionRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


public class NoteCollectionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private INoteCollectionRepository repo;

    @InjectMocks
    private NoteCollectionController controller;

    private NoteCollection collection1;
    private NoteCollection collection2;

    @BeforeEach
    void setup() {
        collection1 = new NoteCollection("Collection 1",1);
        collection2 = new NoteCollection("Collection 2",2);
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void testGetAllCollections() throws Exception {
        when(repo.findAll()).thenReturn(Arrays.asList(collection2, collection1));

        mockMvc.perform(get("/api/collection"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].collectionName").value("Collection 2"))
                .andExpect(jsonPath("$[1].id").value(1))
                .andExpect(jsonPath("$[1].collectionName").value("Collection 1"));

        verify(repo).findAll();
    }

    @Test
    void testGetNoteCollectionById() throws Exception {
        when(repo.findById(1L)).thenReturn(Optional.of(collection1));

        mockMvc.perform(get("/api/collection/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.collectionName").value("Collection 1"));

        when(repo.findById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/collection/2"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(repo).findById(1L);
        verify(repo).findById(2L);
    }

    @Test
    void testGetCollectionsByName() throws Exception {
        when(repo.findAllByCollectionName("Collection 1")).thenReturn(Collections.singletonList(collection1));

        mockMvc.perform(get("/api/collection/search")
                        .param("query", "Collection 1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].collectionName").value("Collection 1"));

        verify(repo).findAllByCollectionName("Collection 1");
    }

    @Test
    void testCreateNoteCollection() throws Exception {
        when(repo.save(any(NoteCollection.class))).thenReturn(collection1);

        mockMvc.perform(post("/api/collection/Collection 1"))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        verify(repo).save(any(NoteCollection.class));
    }

    @Test
    void testUpdateNoteCollectionById() throws Exception {
        when(repo.findById(1L)).thenReturn(Optional.of(collection1));
        when(repo.save(any(NoteCollection.class))).thenReturn(collection1);

        mockMvc.perform(put("/api/collection/1")
                        .contentType("application/json")
                        .content("{\"collectionName\": \"Updated Collection\", \"notes\": []}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.collectionName").value("Updated Collection"));

        when(repo.findById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/collection/2")
                        .contentType("application/json")
                        .content("{\"collectionName\": \"Updated Collection\", \"notes\": []}"))
                .andExpect(status().isNotFound());

        verify(repo).findById(1L);
        verify(repo).findById(2L);
        verify(repo).save(any(NoteCollection.class));
    }

    @Test
    void testDeleteNoteCollectionById() throws Exception {
        when(repo.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/collection/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Note Collection with id 1 deleted"));
    }

    @Test
    void testGetAllCollections_EmptyList() throws Exception {
        when(repo.findAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/collection"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));

        verify(repo).findAll();
    }

    @Test
    void testGetCollectionsByName_EmptyQuery() throws Exception {
        when(repo.findAllByCollectionName("")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/collection/search")
                        .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));

        verify(repo).findAllByCollectionName("");
    }
}
