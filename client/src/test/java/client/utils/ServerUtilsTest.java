package client.utils;

import commons.Note;
import commons.NoteCollection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

public class ServerUtilsTest {
    private ServerUtils serverUtils;

    @BeforeEach
    public void setup() {serverUtils = new ServerUtils();}

    @Test
    public void testCreateReadUpdateDeleteNote() {
        if (!serverUtils.isServerAvailable()) {
            return;
        }
        // add note
        Note testNote = new Note("test note", "this is a test note");
        testNote = serverUtils.addNote(testNote);
        assertNotNull(testNote.getId());

        // get note
        Note retrievedNote = serverUtils.getNote(testNote.getId());
        assertNotNull(retrievedNote, "Note should be retrieved successfully");
        assertEquals("test note", retrievedNote.getTitle());

        // update note
        testNote.setTitle("Updated Title");
        Note updatedNote = serverUtils.updateNote(testNote.getId(), testNote);
        assertNotNull(updatedNote, "Updated note should not be null");
        assertEquals("Updated Title", updatedNote.getTitle(), "Note title should be updated");


        // get note collection
        NoteCollection collection = serverUtils.getCollection();
        assertNotNull(collection, "Note collection should not be null");
        assertTrue(collection.getNotes().size() > 0);

        // delete note
        boolean isDeleted = serverUtils.deleteNote(testNote.getId());
        assertTrue(isDeleted);

        // see if note is gone
        Note deletedNote = serverUtils.getNote(testNote.getId());
        assertNull(deletedNote);
    }
    @Test
    public void testGetNoteSummaries() {
        if (!serverUtils.isServerAvailable()) {
            return;
        }
        Note testNote = new Note("test note", "this is a test note");
        testNote = serverUtils.addNote(testNote);
        assertNotNull(serverUtils.getNoteSummaries(), "Note summaries should not be null");
        assertEquals(serverUtils.getNoteSummaries().getFirst().getId(), testNote.getId());
        assertEquals(serverUtils.getNoteSummaries().getFirst().getTitle(), testNote.getTitle());
        serverUtils.deleteNote(testNote.getId());
    }

}
