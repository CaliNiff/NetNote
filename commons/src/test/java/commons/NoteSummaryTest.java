package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NoteSummaryTest {
    @Test
    void emptySummaryTests(){
        NoteSummary noteSummary = new NoteSummary();
        assertNull(noteSummary.getTitle());
        assertEquals(-1,noteSummary.getId());
    }

    @Test
    void testTrivialMethods(){
        NoteSummary noteSummary = new NoteSummary(2,"titleExample");
        assertEquals(2,noteSummary.getId());
        assertEquals("titleExample",noteSummary.getTitle());
    }

    @Test
    void testIdentity(){
        NoteSummary noteSummary = new NoteSummary(2,"anotherExample");
        assertEquals(new NoteSummary(2,"anotherExample"),noteSummary);
        assertNotSame(new NoteSummary(2,"anotherExample"),noteSummary);
        assertNotEquals(new NoteSummary(3,"anotherExample"),noteSummary);
    }

    @Test
    void stringTests(){
        assertEquals("example", new NoteSummary(2,"example").toString());
    }
}
