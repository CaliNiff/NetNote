package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RangeTest {

    @Test
    void testTrivialMethods(){
        Range range = new Range(2,3);
        assertEquals(2,range.getStartPoint());
        assertEquals(3,range.getEndPoint());

        range.setStartPoint(5);
        range.setEndPoint(7);
        assertEquals(5, range.getStartPoint());
        assertEquals(7,range.getEndPoint());
    }

    @Test
    void testIdentity(){
        Range range = new Range(5,7);
        assertNotEquals(new Range(5,5),range);
        assertNotEquals(new Range(7,7),range);
        assertEquals(new Range(5,7),range);

        assertNotEquals(new Range(2,3).hashCode(),range.hashCode());
        assertEquals(new Range(5,7).hashCode(),range.hashCode());
    }
}
