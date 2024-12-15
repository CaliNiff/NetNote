package client.utils;
import java.util.*;

//Should be used for adding Miscellaneous methods in order to not overcrowd other classes
public class SearchUtils {
    //just a random list of white spaces ig, might be useful later
    private static final String whiteSpaces = " \t\n\r\f";

    public static ArrayList<Integer> search(String note, CharSequence searchBar, boolean matchCase, boolean wholeWord) {

        String newNote = note;
        String newSearchBar = searchBar.toString();

        if (!matchCase) {
            newNote = newNote.toLowerCase();
            newSearchBar = newSearchBar.toLowerCase();
        }
        return wholeWord ? searchWholeWord(newNote,newSearchBar) : normalSearch(newNote,newSearchBar);
    }

    public static ArrayList<Integer> normalSearch(String note, String searchBar) {
        ArrayList<Integer> points = new ArrayList<>();
        int logicallyMaximumStartingPoint = note.length() - searchBar.length() + 1; // no point in checking further
        for (int i=0; i<logicallyMaximumStartingPoint; i++)
        {
            if (note.charAt(i) == searchBar.charAt(0))
            {
                if(checkSearchMatch(note,searchBar,i))
                    points.add(i);
            }
        }
        return points;
    }

    public static boolean checkSearchMatch(String note, String searchBar, int startingPoint) {
        for (int i=0; i<searchBar.length(); i++)
        {
            if (note.charAt(startingPoint+i) != searchBar.charAt(i))
                return false;
        }
        return true;
    }

    public static ArrayList<Integer> searchWholeWord(String note, String searchBar) {
        ArrayList<Integer> points = new ArrayList<>();
        int logicallyMaximumStartingPoint = note.length() - searchBar.length() + 1; // no point in further searching
        for (int i=0; i<logicallyMaximumStartingPoint; i++)
        {
            if (note.charAt(i) == searchBar.charAt(0) && checkPrefixSuffix(note,searchBar,i))
            {
                if(checkSearchMatch(note,searchBar,i))
                    points.add(i);
            }
        }
        return points;
    }

    public static boolean isWhiteSpace(char x) {
        return whiteSpaces.contains(Character.toString(x));
    }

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