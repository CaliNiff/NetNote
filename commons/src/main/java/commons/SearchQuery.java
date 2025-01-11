package commons;

public class SearchQuery {
    private final String searchBar;
    private final boolean matchCase;
    private final boolean matchWord;

    public SearchQuery(String searchBar, boolean matchCase, boolean matchWord) {
        this.searchBar = searchBar;
        this.matchCase = matchCase;
        this.matchWord = matchWord;
    }
    public String getSearchBar() {
        return searchBar;
    }

    public boolean isMatchCase() {
        return matchCase;
    }

    public boolean isMatchWord() {
        return matchWord;
    }


}
