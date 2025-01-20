package client.utils;

import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import jakarta.ws.rs.InternalServerErrorException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ServerUtilsTest {
    private static ServerUtils serverUtils;
    private Note testNote;
    private long collectionId;
    private long collectionId1;

    // Flag to skip cleanup in cases where note and/or collection is being deleted within the test itself
    private boolean skipCleanup;

    // Flag to skip test in the case where server is not running.
    private static boolean skipTesting;

    //Use the actual server if it's running
    @BeforeAll
    public static void setupServer() {
        serverUtils = new ServerUtils();

        //check if the server is running, skip testing otherwise
        if (!serverUtils.isServerAvailable()) {
            System.out.println("Server is not available. Skipping testing.");
            skipTesting = true;
        }
    }
    @BeforeEach
    public void setup() {
        skipCleanup = false;
        collectionId = 0;
        testNote = null;
    }

    @AfterEach
    public void databaseCleanup() {
        if (!skipCleanup){
            if (testNote != null && testNote.getId() != 0) {
                Note existingNote = serverUtils.getNoteById(testNote.getId());
                assertNotNull(existingNote, "Note should exist before deletion");
                boolean isDeleted = serverUtils.deleteNote(testNote.getId());
                assertTrue(isDeleted, "Note should be deleted successfully");
            }
            if (collectionId > 0) {
                String deleteMessage = serverUtils.deleteNoteCollection(collectionId);
                assertEquals(deleteMessage,
                        "Note Collection with id " + collectionId + " deleted");
            }
            if (collectionId1 > 0) {
                String deleteMessage = serverUtils.deleteNoteCollection(collectionId1);
                assertEquals(deleteMessage,
                        "Note Collection with id " + collectionId1 + " deleted");
            }
        }
    }

    @Test
    public void testServerAvailable() {
        assertEquals(skipTesting, !serverUtils.isServerAvailable(),
                "This is more to test the setup method, to make sure " +
                        "that the tests are only done when server is available");
    }

    // generated with the help of chatgpt for writing comments
    @Test
    public void testCreateReadUpdateDeleteNote() {

        if (skipTesting) return;

        // Step 1: Create a collection and check if it was successful
        collectionId = serverUtils.createCollection("Test Collection");
        assertTrue(collectionId > 0, "Collection should be created successfully");

        // Step 2: Add a note to the collection
        testNote = new Note("test note", "this is a test note");
        testNote = serverUtils.addNote(testNote, collectionId);

        // Step 2: Add a note to a non-existent collection



        // Step 3: Retrieve the note and check if the content is correct
        Note retrievedNote = serverUtils.getNoteById(testNote.getId());
        assertNotNull(retrievedNote, "Retrieved note should not be null");
        assertEquals("test note", retrievedNote.getTitle(), "Note title should match");

        // Step 4: Update the note's title
        testNote.setTitle("Updated Title");
        testNote.setDate(new Date());
        serverUtils.updateNote(testNote.getId(), testNote);
        Note updatedNote = serverUtils.getNoteById(testNote.getId());
        assertEquals("Updated Title", updatedNote.getTitle(), "Note title should be updated");

        // Step 4a: Update the note's content
        testNote.setContentWithTimestamp("Updated content as well");
        serverUtils.updateNote(testNote.getId(), testNote);
        testNote = serverUtils.getNoteById(testNote.getId());
        assertEquals("Updated content as well", testNote.getContent(),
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
        serverUtils.updateNote(testNote.getId(), testNote);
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

        // Step 10: Attempt to delete an non-existent note
        assertFalse(serverUtils.deleteNote(testNote.getId()), "Note already deleted");

        skipCleanup = true;
    }

    @Test
    public void testModifyNoteTitle() {

        if (skipTesting) return;

        // Initialize
        testNote = new Note("Title", "Content");
        Note testNote1 = new Note("Title2", "Content");
        collectionId = serverUtils.createCollection("TestCollection");
        testNote = serverUtils.addNote(testNote,collectionId);
        testNote1 = serverUtils.addNote(testNote1,collectionId);


        // Pre-checks
        assertNotNull(testNote, "Note should not be null");

        // Test whether note title is modifiable
        serverUtils.updateNoteTitle(testNote.getId(),"newTitle");
        testNote = serverUtils.getNoteById(testNote.getId());
        assertEquals("newTitle",testNote.getTitle());

        // Test whether duplicates stop note title modification
        assertTrue(serverUtils.checkDuplicateTitles("newTitle",testNote1),
                "Title already taken");
        assertTrue(serverUtils.checkDuplicateTitles("newTitle",testNote),
                "Title already taken, but same note doesn't get special treatment");
        NoteCollection noteCollection = serverUtils.getNoteCollectionById(collectionId);
        assertTrue(serverUtils.checkDuplicateTitles("newTitle",noteCollection),
                "Title already taken");
        assertFalse(serverUtils.checkDuplicateTitles("anotherTitle",testNote),
                "Title available");
        assertFalse(serverUtils.checkDuplicateTitles("anotherTitle",noteCollection),
                "Title available");

        assertTrue(serverUtils.deleteNote(testNote1.getId()), "Deleting a note");
    }

    @Test
    public void testModifyNoteContent(){
        if (skipTesting) return;
        collectionId = serverUtils.createCollection("testCollection");
        Date previousDate = new Date();
        testNote = new Note("Title", "Content");
        testNote = serverUtils.addNote(testNote,collectionId);
        assertNotNull(testNote,"Note shouldn't be null");

        testNote.setContent("differentContent");
        testNote.setTitle("differentTitle");
        testNote.setDate(previousDate);
        testNote = serverUtils.updateNoteContent(testNote.getId(),testNote);
        assertEquals("Content",testNote.getContent(), "Outdated modification shouldn't take effect");
        assertEquals("Title",testNote.getTitle(),"Trivially, outdated modification shouldn't change title");

        testNote.setContent("differentContent");
        testNote.setTitle("differentTitle");
        testNote.setDate(new Date());
        testNote = serverUtils.updateNoteContent(testNote.getId(),testNote);
        assertEquals("differentContent",testNote.getContent(), "Modification should take effect");

        assertEquals("Title",testNote.getTitle(),"Title shouldn't change under any circumstance");
    }

    @Test
    public void testGetNoteSummaries() {

        if (skipTesting) return;

        collectionId = serverUtils.createCollection("Test Collection");
        collectionId1 = serverUtils.createCollection("Test Collection");
        assertTrue(collectionId > 0, "Collection should be created successfully");
        assertTrue(collectionId1 > 0, "Collection should be created successfully");

        testNote = new Note("test note", "this is a test note");
        testNote = serverUtils.addNote(testNote, collectionId);

        assertNotNull(testNote, "Note should be added successfully");

        List<NoteSummary> noteSummaries = serverUtils.getNoteSummaries(collectionId);
        assertNotNull(noteSummaries, "Note summaries should not be null");
        assertFalse(noteSummaries.isEmpty(), "Note summaries list should not be empty");

        boolean noteFound = noteSummaries.stream()
                .anyMatch(summary -> summary.getId() == testNote.getId() && summary.getTitle().equals(testNote.getTitle()));
        assertTrue(noteFound, "The added note should be present in the note summaries");
        noteSummaries = serverUtils.getNoteSummaries(collectionId1);
        boolean noteFoundInOtherCollection = noteSummaries.stream()
                .anyMatch(noteSummary -> noteSummary.getId() == testNote.getId());
        assertFalse(noteFoundInOtherCollection,
                "There shouldn't be a summary of a note added to a collection " +
                        "other than the one declared in the method call.");

        boolean isDeleted = serverUtils.deleteNote(testNote.getId());
        assertTrue(isDeleted, "Note should be deleted successfully");
        noteSummaries = serverUtils.getNoteSummaries(collectionId);
        assertFalse(noteSummaries.stream()
                .anyMatch(summary -> summary.getId() == testNote.getId()), "The deleted note should not be in the summaries");

        //Clear tests
        serverUtils.deleteNoteCollection(collectionId);
        serverUtils.deleteNoteCollection(collectionId1);
        assertNull(serverUtils.getNoteCollectionById(collectionId),
                "Note collection 1 should be deleted");
        assertNull(serverUtils.getNoteCollectionById(collectionId1),
                "Note collection 2 should be deleted");
        skipCleanup = true;
    }


    @Test
    public void testCreateGetDeleteCollection() {

        if (skipTesting) return;

        String collectionName = "New Test Collection";
        collectionId = serverUtils.createCollection(collectionName);
        assertTrue(collectionId > 0, "Collection should be created successfully");

        NoteCollection collection = serverUtils.getNoteCollectionById(collectionId);
        assertNotNull(collection, "Collection should be retrieved successfully");
        assertEquals(collectionName, collection.getCollectionName(), "Collection title should match");

        String isCollectionDeleted = serverUtils.deleteNoteCollection(collectionId);
        assertEquals(isCollectionDeleted, "Note Collection with id " + collectionId + " deleted");

        skipCleanup = true;
    }

    @Test
    public void testSearchCollections() {

        if (skipTesting) return;

        String collectionName = "Test Collection to Search";
        collectionId = serverUtils.createCollection(collectionName);
        assertTrue(collectionId > 0, "Collection should be created successfully");
        assertTrue(serverUtils.collectionExists(collectionId), "Collection should exist");

        List<NoteCollection> searchResults = serverUtils.getAllCollectionsByName(collectionName);
        assertNotNull(searchResults, "Search results should not be null");
        assertFalse(searchResults.isEmpty(), "Search results should not be empty");

        boolean collectionFound = searchResults.stream()
                .anyMatch(collection -> collection.getId() == collectionId &&
                        collection.getCollectionName().equals(collectionName));
        assertTrue(collectionFound, "The created collection should be found in search results");
    }

    @Test
    public void testGetNotesByCollectionId(){
        if (skipTesting) return;
        String collectionName = "ExampleCollection";
        collectionId = serverUtils.createCollection(collectionName);
        NoteCollection noteCollection = new NoteCollection(collectionName, collectionId);
        Note note1 = new Note("title","content",noteCollection);
        Note note2 = new Note("title2","content2",noteCollection);
        Note note3 = new Note("title3","content3",noteCollection);
        note1 = serverUtils.addNote(note1,collectionId);
        note2 = serverUtils.addNote(note2,collectionId);
        note3 = serverUtils.addNote(note3,collectionId);
        note1.setNoteCollection(noteCollection);
        note2.setNoteCollection(noteCollection);
        note3.setNoteCollection(noteCollection);
        assertEquals(List.of(note1,note2,note3),serverUtils.getNotesByCollectionId(collectionId));

        //Clear tests (and check they are cleared)
        serverUtils.deleteNote(note1.getId());
        serverUtils.deleteNote(note2.getId());
        serverUtils.deleteNote(note3.getId());
        serverUtils.deleteNoteCollection(collectionId);

        assertNull(serverUtils.getNoteById(note1.getId()),"Note should be removed");
        assertNull(serverUtils.getNoteById(note2.getId()),"Note should be removed");
        assertNull(serverUtils.getNoteById(note3.getId()),"Note should be removed");
        assertNull(serverUtils.getNoteCollectionById(noteCollection.getId()),
                "NoteCollection should be removed");
        skipCleanup = true;
    }

    @Test
    public void testNonexistence(){
        if (skipTesting)    return;
        testNote = new Note("name", "content");
        assertThrows(IllegalArgumentException.class, () -> serverUtils.addNote(testNote, 0),
                "Can't add note in a non-existent collection");
        assertThrows(InternalServerErrorException.class,
                () -> serverUtils.deleteNoteCollection(0), "Collection non-existent");
        assertFalse(serverUtils.collectionExists(0));

        skipCleanup = true; // literally added nothing
    }
}

