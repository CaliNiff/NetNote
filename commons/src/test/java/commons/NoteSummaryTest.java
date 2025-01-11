package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NoteSummaryTest {
    @Test
    void EmptySummaryTests(){
        NoteSummary noteSummary = new NoteSummary();
        assertNull(noteSummary.getTitle());
    }

    @Test
    void TrivialTest(){
        NoteSummary noteSummary = new NoteSummary(2,"titleExample");
        assertEquals(2,noteSummary.getId());
        assertEquals("titleExample",noteSummary.getTitle());
        assertEquals(new NoteSummary(2,"titleExample"),noteSummary);
        assertNotSame(new NoteSummary(2,"titleExample"),noteSummary);
        assertNotEquals(new NoteSummary(3,"titleExample"),noteSummary);

    }
}
