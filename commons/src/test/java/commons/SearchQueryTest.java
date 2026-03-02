package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class SearchQueryTest {
    private SearchQuery searchQuery;
    private SearchQuery searchQuery2;

    @BeforeEach
    void setup(){
        searchQuery = new SearchQuery("query",true,false);
        searchQuery2 = new SearchQuery("Query2",false,true);
    }

    @Test
    void testTrivialMethods(){

        assertEquals("query",searchQuery.getSearchBar());
        assertEquals("Query2",searchQuery2.getSearchBar());
        assertTrue(searchQuery.isMatchCase());
        assertFalse(searchQuery2.isMatchCase());
        assertFalse(searchQuery.isMatchWord());
        assertTrue(searchQuery2.isMatchWord());
    }

    @Test
    void testIdentity(){

        assertNotEquals(searchQuery,searchQuery2);
        assertNotEquals(searchQuery.hashCode(),searchQuery2.hashCode());

        assertNotSame(new SearchQuery("query",true,false),searchQuery);
        assertEquals(new SearchQuery("query",true,false),searchQuery);

        assertNotSame(new SearchQuery("Query2",false,true).hashCode(),searchQuery2.hashCode());
        assertEquals(new SearchQuery("Query2",false,true).hashCode(),searchQuery2.hashCode());
    }
}
