/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.scenes;

import client.utils.ServerUtils;
import commons.Note;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class MainCtrl {
    private Stage primaryStage;
    private Stage addNoteStage;
    private Stage editTitleStage;

    private NoteOverviewCtrl noteOverviewCtrl;
    private Scene noteOverview;

    private AddNoteCtrl addNoteCtrl;
    private Scene addNote;
    private Scene editTitle;
    private Note currentNote;

    public void initialize(Stage primaryStage,
                           Pair<NoteOverviewCtrl, Parent> noteOverview,
                           Pair<AddNoteCtrl, Parent> addNote,
                           Pair<EditTitleCtrl, Parent> editTitle) {
        this.primaryStage = primaryStage;
        this.noteOverviewCtrl = noteOverview.getKey();
        this.noteOverview = new Scene(noteOverview.getValue());
        this.addNoteCtrl = addNote.getKey();
        this.addNote = new Scene(addNote.getValue());
        this.editTitle = new Scene(editTitle.getValue());

        showNoteOverview();
        primaryStage.show();

        Note hardCodedTestNote = new Note("Welcome to NetNote!",
                "You can begin by creating a new note by pressing \"Add Note\" in the bottom left!");
        loadNoteContent(hardCodedTestNote.getContent());
        loadNoteTitle(hardCodedTestNote.getTitle());
        currentNote = hardCodedTestNote;
    }

    public void showNoteOverview(){
        primaryStage.setTitle("NetNote");
        primaryStage.setScene(noteOverview);
        noteOverviewCtrl.refresh();

    }

    public void showAddNote(String collectionTitle, long collectionId){
        addNoteStage = new Stage();
        addNoteStage.setTitle("Add New Note");
        addNoteStage.setScene(addNote);
        addNoteCtrl.setCollectionTitle(collectionTitle, collectionId);
        addNoteStage.show();
    }

    public void showEditTitle(){
        editTitleStage = new Stage();
        editTitleStage.setTitle("Edit note title");
        editTitleStage.setScene(editTitle);
        editTitleStage.show();
    }

    public void closeAddNote(){
        addNoteStage.close();
        addNoteStage = null;
    }

    public void closeEditTitle(){
        editTitleStage.close();
        editTitleStage = null;
    }

    public String getCurrentNoteTitle(){
        if(noteOverviewCtrl != null){
            String currentTitle = noteOverviewCtrl.getCurrentNoteTitle();
            return currentTitle;
        }
        return null;

    }

    public void refreshOverview(){
        noteOverviewCtrl.refresh();
    }

    public void loadNoteContent(String content) {
        noteOverviewCtrl.displayNoteContent(content);
    }
    public void loadNoteTitle(String title) {
        noteOverviewCtrl.displayNoteTitle(title);
    }
    public Note getCurrentNote(){
        if(currentNote != null){
            return this.currentNote;
        }
        return null;
    }
    public void setCurrentNote(Note currentNote) {
        this.currentNote = currentNote;
    }
}