package client.utils;

import commons.Note;
import commons.NoteCollection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ServerUtilsTest {
    private ServerUtils serverUtils;

    @BeforeEach
    public void setup() {serverUtils = new ServerUtils();}

    // generated with the help of chatgpt for writing comments
    @Test
    public void testCreateReadUpdateDeleteNote() {
        // Check if the server is available, if not, skip the test
        if (!serverUtils.isServerAvailable()) {
            return;
        }

        // Step 1: Create a collection and check if it was successful
        long collectionId = serverUtils.createCollection("Test Collection");
        assertTrue(collectionId > 0, "Collection should be created successfully");

        // Step 2: Add a note to the collection
        Note testNote = new Note("test note", "this is a test note");
        testNote = serverUtils.addNote(testNote, collectionId);
        assertNotNull(testNote.getId(), "Note ID should be assigned after creation");

        // Step 3: Retrieve the note and check if the content is correct
        Note retrievedNote = serverUtils.getNote(testNote.getId());
        assertNotNull(retrievedNote, "Retrieved note should not be null");
        assertEquals("test note", retrievedNote.getTitle(), "Note title should match");

        // Step 4: Update the note's title
        testNote.setTitle("Updated Title");
        Note updatedNote = serverUtils.updateNote(testNote.getId(), testNote);
        assertNotNull(updatedNote, "Updated note should not be null");
        assertEquals("Updated Title", updatedNote.getTitle(), "Note title should be updated");

        // Step 5: Get the note collection and ensure it's not empty
        List<NoteCollection> collections = serverUtils.getAllCollections();
        assertNotNull(collections, "Note collections should not be null");
        assertFalse(collections.isEmpty(), "Collections list should not be empty");

        // Step 6: Delete the note
        boolean isDeleted = serverUtils.deleteNote(testNote.getId());
        assertTrue(isDeleted, "Note should be deleted successfully");

        // Step 7: Attempt to retrieve the deleted note and ensure it's not found
        Note deletedNote = serverUtils.getNote(testNote.getId());
        assertNull(deletedNote, "Deleted note should return null");

        // Step 8: Finally, delete the collection
        String isCollectionDeleted = serverUtils.deleteNoteCollection(collectionId);
        assertEquals(isCollectionDeleted, "Note Collection with id " + collectionId + " deleted");
    }

    //TODO properly implement this test <- make sure it removes all things added from the database
//    @Test
//    public void testGetNoteSummaries() {
//        if (!serverUtils.isServerAvailable()) {
//            return;
//        }
//
//        Note testNote = new Note("test note", "this is a test note");
//        testNote = serverUtils.addNote(testNote,1);
//        assertNotNull(serverUtils.getNoteSummaries(), "Note summaries should not be null");
//        assertEquals(serverUtils.getNoteSummaries().getFirst().getId(), testNote.getId());
//        assertEquals(serverUtils.getNoteSummaries().getFirst().getTitle(), testNote.getTitle());
//        serverUtils.deleteNote(testNote.getId());
//    }

}
