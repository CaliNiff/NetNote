package commons;

import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class NoteTest {

    @Test
    void testTrivialMethods(){
        Note note1 = new Note("theTitle","theContent");
        assertEquals("theTitle",note1.getTitle());
        assertEquals("theContent",note1.getContent());
        assertNull(note1.getNoteCollection());

        note1.setTitle("otherTitle");
        note1.setContent("otherContent");
        assertEquals("otherTitle",note1.getTitle());
        assertEquals("otherContent",note1.getContent());

        NoteCollection noteCollection = new NoteCollection("name", List.of(note1));
        note1.setNoteCollection(noteCollection);
        assertEquals(noteCollection,note1.getNoteCollection());
    }

    @Test
    void testIdentity(){
        Note note = new Note("otherNote","otherContent");
        Note note1 = new Note("theTitle","theContent");
        assertNotEquals(note,note1);

        note.setTitle("theTitle");
        note.setContent("theContent");
        note.setId(note1.getId());
        note.setNoteCollection(note1.getNoteCollection());
        assertNotSame(note1,note);
        assertEquals(note,note1);
        note.setTitle("222");
        assertNotEquals(note,note1);
        assertNotEquals(note.hashCode(),note1.hashCode());

        note.setTitle(note1.getTitle());
        assertEquals(note.hashCode(),note1.hashCode());
    }

    @Test
    void testSpecialConstructors(){
        Note note = new Note();
        assertNull(note.getTitle());
        assertNull(note.getContent());
        assertEquals(0,note.getId());

        assertEquals(4,new Note(4).getId());

        note = new Note("title","content",3);

        assertEquals("title",note.getTitle());
        assertEquals("content",note.getContent());
        assertEquals(3,note.getId());
    }

    @Test
    void testAllTheDateBs() {
        Date referenceDate = new Date();
        for (int i=1; i<=10000; i++) {} // wait a bit except the wait method is not working for some reason
        Note note = new Note("xxx","yyy",new Date());

        note.setContentWithTimestamp("content");
        assertEquals("content",note.getContent());
        note.setContentWithPriority("anotherContent",referenceDate);
        assertNotEquals("anotherContent",note.getContent());

        Date currentDate = note.getDate();

        note.setContent("xxx");
        assertEquals(currentDate, note.getDate());
    }
}
