package client.utils;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//Should be used for adding Miscellaneous methods in order to not overcrowd other classes
public class SearchUtils {
    //just a random list of white spaces ig, might be useful later
    private static final String whiteSpaces = " \t\n\r\f"; // a string of all recognized white spaces

    /**
     * the search itself. What we do is check at every index if there is a match
     * Should be sped up by multi-threading (in theory)
     * @param note note to look in
     * @param searchBar query
     * @param Case whether to match case
     * @param wholeWord whether to match string entirely
     * @return a bunch of starting points where the search matches
     */
    public static ArrayList<Integer> search(String note, String searchBar, boolean Case, boolean wholeWord) {
        if (note.length() < searchBar.length())
            return new ArrayList<>();
        String newNote = note;
        String newSearchBar = searchBar;

        if (!Case) {
            newNote = newNote.toLowerCase();
            newSearchBar = newSearchBar.toLowerCase();
        }
        if (wholeWord)
            return searchWholeWord(newNote,newSearchBar);
        return normalSearch(newNote,newSearchBar);
    }

    /**
     * search without wholeWord
     * @param note note
     * @param searchBar query
     * @return a bunch of starting points where the search matches
     */
    public static ArrayList<Integer> normalSearch(String note, String searchBar) {
        ArrayList<Integer> points = new ArrayList<>();
        int logicallyMaximumStartingPoint = note.length() - searchBar.length() + 1;
        ExecutorService executor = Executors.newFixedThreadPool(logicallyMaximumStartingPoint); // Create a thread pool
        List<Callable<Integer>> tasks = new ArrayList<>(); // List of tasks
        for (int i=0; i<logicallyMaximumStartingPoint; i++)
        {
            final int _i = i;
            tasks.add(() -> {
                if (checkSearchMatch(note, searchBar, _i))
                    points.add(_i);
                return null;
            });
        }
        try {
            executor.invokeAll(tasks);
            executor.shutdown();
        } catch (InterruptedException e) {
            return new ArrayList<>();
        }
        Collections.sort(points);
        return points;
    }

    /**
     * check for occurrence in this exact point
     * @param note the note
     * @param searchBar the query
     * @param startingPoint the starting point for the match
     * @return whether there is a match
     */
    public static boolean checkSearchMatch(String note, String searchBar, int startingPoint) {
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
    public static ArrayList<Integer> searchWholeWord(String note, String searchBar) {
        ArrayList<Integer> points = new ArrayList<>();
        int logicallyMaximumStartingPoint = note.length() - searchBar.length() + 1;

        ExecutorService executor = Executors.newFixedThreadPool(logicallyMaximumStartingPoint); // Create a thread pool
        List<Callable<Integer>> tasks = new ArrayList<>(); // List of tasks
        for (int i=0; i<logicallyMaximumStartingPoint; i++)
        {
            final int _i = i;
            tasks.add(() -> {
                if (checkPrefixSuffix(note,searchBar,_i) && checkSearchMatch(note, searchBar, _i))
                    points.add(_i);
                return null;
            });
        }
        try {
            executor.invokeAll(tasks);
            executor.shutdown();
        } catch (InterruptedException e) {
            return new ArrayList<>();
        }
        Collections.sort(points);
        return points;
    }

    /**
     * whether a character is a white space
     * @param x the char in question
     * @return whether that's true or not
     */
    public static boolean isWhiteSpace(char x) {
        return whiteSpaces.contains(Character.toString(x));
    }

    /**
     * check whether a string is completely separate as an occurrence
     * @param note the note
     * @param searchBar the query
     * @param startingPoint the reference point
     * @return whether that's true or not
     */
    public static boolean checkPrefixSuffix(String note, String searchBar, int startingPoint) {
        int afterEndPoint = startingPoint + searchBar.length();
        return (startingPoint == 0 || // it's the beginning
                isWhiteSpace(note.charAt(startingPoint-1)) || // previous is a white space
                isWhiteSpace(searchBar.charAt(0))) && // the search itself has a white space at the beginning
                (afterEndPoint == note.length() || // after is the end
                isWhiteSpace(note.charAt(afterEndPoint)) || // after is a white space
                isWhiteSpace(searchBar.charAt(searchBar.length()-1))); // the search itself has a white space at the end
    }
}