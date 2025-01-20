package commons;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SearchQuery that = (SearchQuery) o;
        return isMatchCase() == that.isMatchCase() && isMatchWord() == that.isMatchWord()
                && Objects.equals(getSearchBar(), that.getSearchBar());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSearchBar(), isMatchCase(), isMatchWord());
    }
}
