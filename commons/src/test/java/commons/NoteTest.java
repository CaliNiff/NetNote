package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NoteTest {

    @Test
    void TrivialTests(){
        Note note = new Note();
        Note note1 = new Note();
        assertNotSame(note1,note);
        assertEquals(note,note1);

        note.setTitle("222");
        assertNotEquals(note,note1);
    }
}
