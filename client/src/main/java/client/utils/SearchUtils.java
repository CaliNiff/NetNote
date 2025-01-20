package client.utils;

import commons.SearchQuery;


import java.util.ArrayList;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

//Should be used for adding Miscellaneous methods in order to not overcrowd other classes
public class SearchUtils {
    //just a random list of white spaces ig, might be useful later
    private static final String whiteSpaces = " \t\n\r\f"; // a string of all recognized white spaces
    /**
     * the search itself. What we do is check at every index if there is a match
     * Should be sped up by multi-threading (in theory)
     * @param note note to look in
     * @param searchQuery entire search query (with matches n all that)
     * @return a bunch of starting points where the search matches
     */
    public int search(String note, SearchQuery searchQuery) {
        if (note.length() < searchQuery.getSearchBar().length())
            return 0;
        String newNote = note;
        String newSearchBar = searchQuery.getSearchBar();

        if (!searchQuery.isMatchCase()) {
            newNote = newNote.toLowerCase();
            newSearchBar = newSearchBar.toLowerCase();
        }
        return searchQuery.isMatchWord() ? searchWholeWord(newNote,newSearchBar) :
                normalSearch(newNote,newSearchBar);
    }

    /**
     * search without wholeWord
     * @param note note
     * @param searchBar query
     * @return a bunch of starting points where the search matches
     */
    public int normalSearch(String note, String searchBar) {
        int logicallyMaximumStartingPoint = note.length() - searchBar.length() + 1;
        int numberOfThreads = Math.min(logicallyMaximumStartingPoint, Runtime.getRuntime().availableProcessors());
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);

        // List of tasks for each index
        List<Callable<Integer>> tasks = new ArrayList<>();

        for (int i = 0; i < logicallyMaximumStartingPoint; i++) {
            final int index = i; // Final variable for use in lambda
            tasks.add(() -> checkSearchMatch(note, searchBar, index) ? 1 : 0);
        }

        int count = 0;

        try {
            List<Future<Integer>> results = executor.invokeAll(tasks);
            for (Future<Integer> result : results){
                count += result.get();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            executor.shutdown(); // Always shut down the executor to release resources
        }

        return count;
    }

    /**
     * check for occurrence in this exact point
     * @param note the note
     * @param searchBar the query
     * @param startingPoint the starting point for the match
     * @return whether there is a match
     */
    public boolean checkSearchMatch(String note, String searchBar, int startingPoint) {
        for (int i=0; i<searchBar.length(); i++)
            if (note.charAt(startingPoint+i) != searchBar.charAt(i))
                return false;
        return true;
    }

    /**
     * search with wholeWord on
     * @param note note
     * @param searchBar query
     * @return a bunch of indices representing the starting points at which the search matches
     */
    public int searchWholeWord(String note, String searchBar) {
        int logicallyMaximumStartingPoint = note.length() - searchBar.length() + 1;
        int numberOfThreads = Math.min(logicallyMaximumStartingPoint, Runtime.getRuntime().availableProcessors());
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);

        // List of tasks for each index
        List<Callable<Integer>> tasks = new ArrayList<>();

        for (int i = 0; i < logicallyMaximumStartingPoint; i++) {
            final int index = i; // Final variable for use in lambda
            tasks.add(() -> checkPrefixSuffix(note,searchBar,index)
                    && checkSearchMatch(note, searchBar, index) ? 1 : 0);
        }

        int count = 0;

        try {
            List<Future<Integer>> results = executor.invokeAll(tasks);
            for (Future<Integer> result : results){
                count += result.get();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            executor.shutdown(); // Always shut down the executor to release resources
        }

        return count;
    }

    /**
     * whether a character is a white space
     * @param x the char in question
     * @return whether that's true or not
     */
    public boolean isWhiteSpace(char x) {
        return whiteSpaces.contains(Character.toString(x));
    }

    /**
     * check whether a string is completely separate as an occurrence
     * @param note the note
     * @param searchBar the query
     * @param startingPoint the reference point
     * @return whether that's true or not
     */
    public boolean checkPrefixSuffix(String note, String searchBar, int startingPoint) {
        int afterEndPoint = startingPoint + searchBar.length();
        return (startingPoint == 0 || // it's the beginning
                isWhiteSpace(note.charAt(startingPoint-1)) || // previous is a white space
                isWhiteSpace(searchBar.charAt(0))) && // the search itself has a white space at the beginning
                (afterEndPoint == note.length() || // after is the end
                isWhiteSpace(note.charAt(afterEndPoint)) || // after is a white space
                isWhiteSpace(searchBar.charAt(searchBar.length()-1))); // the search itself has a white space at the end
    }
}