package commons;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class NoteCollectionTest {

    @Test
    void testSpecificConstructors(){
        NoteCollection noteCollection = new NoteCollection("String");
        assertNotNull(noteCollection.getNotes());
        assertEquals(new NoteCollection("String", List.of()),noteCollection);

        noteCollection = new NoteCollection("collection",10);
        assertEquals("collection",noteCollection.getCollectionName());
        assertEquals(10,noteCollection.getId());

        noteCollection = new NoteCollection();
        assertNotNull(noteCollection);
        assertNull(noteCollection.getNotes());
        assertNull(noteCollection.getCollectionName());
        assertEquals(0L,noteCollection.getId());
    }

    @Test
    void testTrivialMethods(){
        NoteCollection noteCollection = new NoteCollection("collection",
                List.of(new Note("title","content"),new Note()));
        assertEquals(List.of(new Note("title","content"),new Note()), noteCollection.getNotes());
        assertEquals("collection",noteCollection.getCollectionName());

        noteCollection.setId(100);
        assertEquals(100L,noteCollection.getId());
        noteCollection.setCollectionName("anotherName");
        assertEquals("anotherName", noteCollection.getCollectionName());
    }

    @Test
    void testMiscMethods(){
        NoteCollection noteCollection = new NoteCollection ("collection");
        Note note0 = new Note("x","y");
        note0.setId(0);
        Note note1 = new Note("a","b");
        note1.setId(1);
        Note note2 = new Note();
        note2.setId(2);
        noteCollection.setNotes(List.of(note0, note1, note2));
        long id0 = noteCollection.getNotes().get(0).getId();
        long id1 = noteCollection.getNotes().get(1).getId();
        long id2 = noteCollection.getNotes().get(2).getId();
        assertEquals(note2,noteCollection.getNoteById(id2));
        assertEquals(note0,noteCollection.getNoteById(id0));
        assertEquals(note1,noteCollection.getNoteById(id1));
    }

    @Test
    void testIdentity(){
        NoteCollection noteCollection = new NoteCollection("Name",2);
        NoteCollection noteCollection_Same = new NoteCollection("Name", 2);
        NoteCollection noteCollection2_DifferentId = new NoteCollection("Name", 3);
        NoteCollection noteCollection3_DifferentName = new NoteCollection("Names", 2);

        assertNotSame(noteCollection_Same,noteCollection, "They shouldn't be same");
        assertEquals(noteCollection_Same, noteCollection, "Same id should be equal");
        assertEquals(noteCollection_Same.hashCode(),noteCollection.hashCode());

        assertEquals(noteCollection3_DifferentName, noteCollection,
                "Same id should be same regardless of name, " +
                        "assume there would be an error if this would ever be a case");
        assertEquals(noteCollection3_DifferentName.hashCode(), noteCollection.hashCode());

        assertNotEquals(noteCollection2_DifferentId,noteCollection, "Id different means they're different");
        assertNotEquals(noteCollection2_DifferentId.hashCode(),noteCollection.hashCode());
    }

    @Test
    void testToString(){
        assertEquals("collection's name", new NoteCollection("collection's name",69).toString());
    }
}
