package client.utils;

import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ServerUtilsTest {
    private ServerUtils serverUtils;
    private Note testNote;
    private long collectionId;

    // Flag to skip cleanup in cases where note and/or collection is being deleted within the test itself
    private boolean skipCleanup = false;

    // Flag to skip test in the case where server is not running.
    private boolean skipTesting = false;

    @BeforeEach
    public void setup() {
        serverUtils = new ServerUtils();

        //check if the server is running, skip testing if not
        if (!serverUtils.isServerAvailable() && !skipTesting) {
            System.out.println("Server is not available. Skipping testing.");
            skipTesting = true;
        }
    }

    @AfterEach
    public void databaseCleanup() {
        if (skipCleanup) {
            skipCleanup = false;
        }else {
            if (testNote != null && testNote.getId() != 0) {
                Note existingNote = serverUtils.getNoteById(testNote.getId());
                assertNotNull(existingNote, "Note should exist before deletion");
                boolean isDeleted = serverUtils.deleteNote(testNote.getId());
                assertTrue(isDeleted, "Note should be deleted successfully");
            }
            if (collectionId > 0) {
                String deleteMessage = serverUtils.deleteNoteCollection(collectionId);
                assertEquals(deleteMessage, "Note Collection with id " + collectionId + " deleted");
            }

        }
    }
    // generated with the help of chatgpt for writing comments
    @Test
    public void testCreateReadUpdateDeleteNote() {

        if (skipTesting) return;

        // Step 1: Create a collection and check if it was successful
        long collectionId = serverUtils.createCollection("Test Collection");
        assertTrue(collectionId > 0, "Collection should be created successfully");

        // Step 2: Add a note to the collection
        Note testNote = new Note("test note", "this is a test note");
        testNote = serverUtils.addNote(testNote, collectionId);

        // Step 3: Retrieve the note and check if the content is correct
        Note retrievedNote = serverUtils.getNoteById(testNote.getId());
        assertNotNull(retrievedNote, "Retrieved note should not be null");
        assertEquals("test note", retrievedNote.getTitle(), "Note title should match");

        // Step 4: Update the note's title
        serverUtils.updateNoteTitle(testNote.getId(), "Updated Title");
        Note updatedNote = serverUtils.getNoteById(testNote.getId());
        assertEquals("Updated Title", updatedNote.getTitle(), "Note title should be updated");

        // Step 4a: Update the note's content
        testNote.setContentWithTimestamp("Updated content as well");
        serverUtils.updateNoteContent(testNote.getId(), testNote);
        updatedNote = serverUtils.getNoteById(testNote.getId());
        assertEquals("Updated content as well", updatedNote.getContent(),
                "Note content should be updated");

        // Step 4b: Update the note as a whole
        testNote.setTitle("new");
        testNote.setContentWithTimestamp("revolutionary!");
        serverUtils.updateNote(testNote.getId(),testNote);
        assertEquals("new",testNote.getTitle(),"Note title should be modified");
        assertEquals("revolutionary!",testNote.getContent(), "Note content should be modified");

        // Step 5: Update the note's date
        Date date = new Date();
        testNote.setDate(date);
        for (int i=1; i<=50000; i++){} // wait some time, wait method kinda breaks this for some reason
        updatedNote = serverUtils.updateNote(testNote.getId(), testNote);
        assertNotNull(updatedNote, "Updated note should not be null");
        assertEquals(date,updatedNote.getDate(), "Note's last modified date should be updated");

        // Step 5a: Don't allow outdated changes on the Note
        date = new Date();
        for (int i=1; i<=50000; i++){}
        testNote.setContentWithTimestamp("updatedContent");
        updatedNote = serverUtils.updateNote(testNote.getId(), testNote);
        testNote.setContent("outdatedContent");
        testNote.setDate(date);
        updatedNote = serverUtils.updateNote(testNote.getId(), testNote);

        assertNotNull(updatedNote, "Updated note should not be null");
        assertNotEquals("outdatedContent", updatedNote.getContent(),
                "outdated content shouldn't make it to the list");

        // Step 6: Get the note collection and ensure it's not empty
        List<NoteCollection> collections = serverUtils.getAllCollections();
        assertNotNull(collections, "Note collections should not be null");
        assertFalse(collections.isEmpty(), "Collections list should not be empty");

        // Step 7: Delete the note
        boolean isDeleted = serverUtils.deleteNote(testNote.getId());
        assertTrue(isDeleted, "Note should be deleted successfully");

        // Step 8: Attempt to retrieve the deleted note and ensure it's not found
        Note deletedNote = serverUtils.getNoteById(testNote.getId());
        assertNull(deletedNote, "Deleted note should return null");

        // Step 9: Finally, delete the collection
        String isCollectionDeleted = serverUtils.deleteNoteCollection(collectionId);
        assertEquals(isCollectionDeleted, "Note Collection with id " + collectionId + " deleted");
    }

    @Test
    public void testGetNoteSummaries() {

        if (skipTesting) return;

        long collectionId1 = serverUtils.createCollection("Test Collection");
        long collectionId2 = serverUtils.createCollection("Test Collection");
        assertTrue(collectionId1 > 0, "Collection should be created successfully");
        assertTrue(collectionId2 > 0, "Collection should be created successfully");

        testNote = new Note("test note", "this is a test note");
        testNote = serverUtils.addNote(testNote, collectionId1);

        assertNotNull(testNote, "Note should be added successfully");

        List<NoteSummary> noteSummaries = serverUtils.getNoteSummaries(collectionId1);
        assertNotNull(noteSummaries, "Note summaries should not be null");
        assertFalse(noteSummaries.isEmpty(), "Note summaries list should not be empty");

        boolean noteFound = noteSummaries.stream()
                .anyMatch(summary -> summary.getId() == testNote.getId() && summary.getTitle().equals(testNote.getTitle()));
        assertTrue(noteFound, "The added note should be present in the note summaries");
        noteSummaries = serverUtils.getNoteSummaries(collectionId2);
        boolean noteFoundInOtherCollection = noteSummaries.stream()
                .anyMatch(noteSummary -> noteSummary.getId() == testNote.getId());
        assertFalse(noteFoundInOtherCollection,
                "There shouldn't be a summary of a note added to a collection " +
                        "other than the one declared in the method call.");

        boolean isDeleted = serverUtils.deleteNote(testNote.getId());
        assertTrue(isDeleted, "Note should be deleted successfully");
        skipCleanup = true;

        noteSummaries = serverUtils.getNoteSummaries(collectionId1);
        assertFalse(noteSummaries.stream()
                .anyMatch(summary -> summary.getId() == testNote.getId()), "The deleted note should not be in the summaries");
    }


    @Test
    public void testCreateGetDeleteCollection() {

        if (skipTesting) return;

        String collectionName = "New Test Collection";
        long collectionId = serverUtils.createCollection(collectionName);
        assertTrue(collectionId > 0, "Collection should be created successfully");

        NoteCollection collection = serverUtils.getNoteCollectionById(collectionId);
        assertNotNull(collection, "Collection should be retrieved successfully");
        assertEquals(collectionName, collection.getCollectionName(), "Collection title should match");

        String isCollectionDeleted = serverUtils.deleteNoteCollection(collectionId);
        assertEquals(isCollectionDeleted, "Note Collection with id " + collectionId + " deleted");
    }

    @Test
    public void testSearchCollections() {

        if (skipTesting) return;

        String collectionName = "Test Collection to Search";
        long collectionId = serverUtils.createCollection(collectionName);
        assertTrue(collectionId > 0, "Collection should be created successfully");

        List<NoteCollection> searchResults = serverUtils.getAllCollectionsByName(collectionName);
        assertNotNull(searchResults, "Search results should not be null");
        assertFalse(searchResults.isEmpty(), "Search results should not be empty");

        boolean collectionFound = searchResults.stream()
                .anyMatch(collection -> collection.getId() == collectionId && collection.getCollectionName().equals(collectionName));
        assertTrue(collectionFound, "The created collection should be found in search results");

        String isCollectionDeleted = serverUtils.deleteNoteCollection(collectionId);
        assertEquals(isCollectionDeleted, "Note Collection with id " + collectionId + " deleted");
    }

    @Test
    public void testGetNotesByCollectionId(){
        if (skipTesting) return;
        String collectionName = "ExampleCollection";
        long collectionId = serverUtils.createCollection(collectionName);
        NoteCollection noteCollection = new NoteCollection(collectionName, collectionId);
        Note note1 = new Note("title","content",noteCollection);
        Note note2 = new Note("title2","content2",noteCollection);
        note1 = serverUtils.addNote(note1,collectionId);
        note2 = serverUtils.addNote(note2,collectionId);
        note1.setNoteCollection(noteCollection);
        note2.setNoteCollection(noteCollection);
        assertEquals(List.of(note1,note2),serverUtils.getNotesByCollectionId(collectionId));
    }
}
