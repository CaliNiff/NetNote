package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

@Entity
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @JsonProperty("title")
    private String title;
    @JsonIgnore
    private String markdownContent;
    @JsonProperty("content")
    private String rawContent;
    @ManyToOne
    @JoinColumn(name = "note_collection_id")
    private NoteCollection noteCollection;

    @SuppressWarnings("unused")
    public Note() {
        // for object mapper
    }

    public Note(String title, String rawContent) {
        this.title = title;
        this.rawContent = rawContent;
        this.markdownContent = parseInput(rawContent);
    }

    private String parseInput(String s){
        /// Code written with the help of the commonmark documentation - https://github.com/commonmark/commonmark-java/blob/main/commonmark/src/main/java/org/commonmark/parser/Parser.java
        Parser parser = Parser.builder().build();
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(parser.parse(s));
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setContent(String rawContent){
        this.rawContent = rawContent;
        this.markdownContent = parseInput(rawContent);
    }

    public String getContent() {
        return rawContent; // TODO To be changed and extended after Mees' branch is merged
    }

    public void setId(long id){
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setNoteCollection(NoteCollection noteCollection) {
        this.noteCollection = noteCollection;
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
