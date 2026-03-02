package commons;

import org.junit.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class TagTest {
    @Test
    public void testTrivialMethods(){
        Tag tag = new Tag("Name", 2L);
        tag.setId(2L);
        assertEquals("Name",tag.getName());
        assertEquals(2L,tag.getId());
    }

    @Test
    public void testIdentity(){
        Tag tag = new Tag("Name",2L);
        Tag tag2 = new Tag("differentName",2L);
        tag.setId(1L);
        tag2.setId(1L);
        assertEquals(tag, tag2,
                "They should be equal by our convention, the differences should be an error," +
                        "or the conventions have changed (in which case change this)");
        assertEquals(tag.hashCode(),tag2.hashCode(),
                "They should be equal by our convention, the differences should be an error, " +
                        "or the conventions have changed (in which case change this)");

        tag.setId(2L);
        assertNotEquals(tag,tag2, "No longer equal by convention");
        assertNotEquals(tag.hashCode(),tag2.hashCode(), "No longer equal by convention");

        Tag tag3 = new Tag("Name", 2L);
        tag3.setId(3L);
        assertNotEquals(tag,tag3, "Not equal by convention");
        assertNotEquals(tag,tag3, "Not equal by convention");
    }

    @Test
    public void testString(){
        assertEquals("noteName", new Tag("noteName",11L).toString());
        assertEquals("efsfsesfasfasf", new Tag("efsfsesfasfasf",14L).toString());

        assertNotEquals("anything else", new Tag("232",69L).toString());
    }
}
