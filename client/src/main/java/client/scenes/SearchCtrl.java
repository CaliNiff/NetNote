package client.scenes;

import client.utils.SearchUtils;
import client.utils.ServerUtils;
import commons.*;

import commons.SearchQuery;
import jakarta.inject.Inject;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.ArrayList;
import java.util.List;

public class SearchCtrl {
    private final ServerUtils serverUtils;
    private final SearchQuery searchBar;
    private List<NoteSummary> searchList;

    private static String highlightPrefix = "==";
    private static String highlightSuffix = "==";
    /**
     * strictly use searchCtrl with an object to remain loyal to the other ctrl schemes
     * @param serverUtils the server-client contact
     */
    @Inject
    public SearchCtrl(ServerUtils serverUtils, SearchQuery searchBar) {
        this.serverUtils = serverUtils;
        this.searchBar = searchBar;
        searchList = new ArrayList<>();
    }

    public static TextFlow createHighlightedLabel(String content, List<Range> highlights) {
        TextFlow textFlow = new TextFlow();
        if (highlights.isEmpty()) {
            textFlow.getChildren().add(new Text(content));
            return textFlow;
        }
        Range anterior = highlights.getFirst();
        if (anterior.getStartPoint() != 0)
            textFlow.getChildren().add(new Text(content.substring(0, anterior.getStartPoint())));

        Text text = new Text(content.substring
        (anterior.getStartPoint(), anterior.getEndPoint()));
        text.setStyle("-fx-text-fill: blue;");
        textFlow.getChildren().add(text);

        if (highlights.size() != 1) {
            for (int i = 1; i < highlights.size(); i++) {
                Range range = highlights.get(i);
                textFlow.getChildren().add(new Text(content.substring
                        (anterior.getEndPoint(),range.getStartPoint())));
                text = new Text(content.substring
                        (range.getStartPoint(), range.getEndPoint()));
                text.setStyle("-fx-font-size:100px; -rtfx-background-color: orangered;");
                //text.(Color.web("77e6b3"));
                textFlow.getChildren().add(text);

                anterior = range;
            }
        }
        if (highlights.getLast().getEndPoint() != content.length())
            textFlow.getChildren().add(new Text(content.substring
                    (highlights.getLast().getEndPoint())));
        TextFlow textFlow1 = new TextFlow();
        textFlow1.getChildren().addAll(textFlow.getChildren());
        //textFlow1.setStyle("-fx-font-size:100px; -fx-background-color: orangered;");
        textFlow.getChildren().addAll(textFlow1.getChildren());
        return textFlow1;
    }

    public static String highlightCover(String text) {
        return highlightPrefix + text + highlightSuffix;
    }
    public static void createHighlight(TextArea textArea, List<Range> highlights) {
        for (Range range : highlights) {
            textArea.selectRange(range.getStartPoint(),range.getEndPoint());
            textArea.setStyle("-fx-control-inner-background: yellow;");
        }
        textArea.deselect();
    }

    /**
     * get the list of search matches found
     * @return the list
     */
    public List<NoteSummary> getSearchList() {
        return searchList;
    }

    /**
     * modifies the list of notes on the front end depending on the search input
     */
    void search() {
        searchList = new ArrayList<>();

        List<NoteCollection> noteList = serverUtils.getAllCollections();
        for (NoteCollection noteCollection : noteList) {
            List<Note> notes = noteCollection.getNotes();
            for (Note note : notes) {
                List<Integer> resultTitle = SearchUtils.search(note.getTitle(), searchBar);
                List<Integer> resultContent = SearchUtils.search(note.getContent(), searchBar);
                if (!resultTitle.isEmpty() || !resultContent.isEmpty()) {
                    note.setTitle(note.getTitle() + " (" + (resultTitle.size() + resultContent.size()) + " found)");
                    NoteSummary noteSummary = new NoteSummary(note,allPoints(resultTitle),allPoints(resultContent));
                    searchList.add(noteSummary);
                }
            }
        }
        //For now this just takes the first NoteCollection it finds (i.e. Main Collection)
        //TODO: modify the code below to work for multiple note collections once they're implemented
    }

    List<Range> allPoints(List <Integer> startingPoints)
    {
        List <Range> points = new ArrayList<>();
        Range lastPoint = new Range(-1,-1);
        int length = searchBar.getSearchBar().length();
        for (int point : startingPoints)
        {
            if (lastPoint.getStartPoint() == -1) {
                lastPoint = new Range(point, point + length);
                continue;
            }
            if (point <= lastPoint.getEndPoint())
            {
                lastPoint.setEndPoint(point+length);
            }
            else
            {
                points.add(lastPoint);
                lastPoint = new Range(point,point + length);
            }
        }
        if (lastPoint.getStartPoint()!=-1)
            points.add(lastPoint);
        return points;
    }
}
