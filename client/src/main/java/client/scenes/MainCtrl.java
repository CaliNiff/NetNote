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

import client.utils.misc.DisplayUtils;
import client.utils.ServerUtils;
import commons.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class MainCtrl {
    private Stage primaryStage;
    private Stage addNoteStage;
    private Stage editTitleStage;
    private Stage collectionOverviewStage;
    private Stage addCollectionStage;

    private NoteOverviewCtrl noteOverviewCtrl;
    private Scene noteOverview;

    private AddNoteCtrl addNoteCtrl;
    private Scene addNote;

    private EditTitleCtrl editTitleCtrl;
    private Scene editTitle;

    private CollectionOverviewCtrl collectionOverviewCtrl;
    private Scene collectionOverview;

    private AddCollectionCtrl addCollectionCtrl;
    private Scene addCollection;

    private ServerUtils serverUtils;
    private DisplayUtils displayUtils;

    public void initialize(Stage primaryStage,
                           ServerUtils serverUtils,
                           Pair<NoteOverviewCtrl, Parent> noteOverview,
                           Pair<AddNoteCtrl, Parent> addNote,
                           Pair<EditTitleCtrl, Parent> editTitle,
                           Pair<CollectionOverviewCtrl, Parent> collectionOverview,
                           Pair<AddCollectionCtrl, Parent> addCollection) {
        this.primaryStage = primaryStage;
        this.noteOverviewCtrl = noteOverview.getKey();
        this.noteOverview = new Scene(noteOverview.getValue());
        this.addNoteCtrl = addNote.getKey();
        this.addNote = new Scene(addNote.getValue());
        this.editTitleCtrl = editTitle.getKey();
        this.editTitle = new Scene(editTitle.getValue());
        this.collectionOverviewCtrl = collectionOverview.getKey();
        this.collectionOverview = new Scene(collectionOverview.getValue());
        this.addCollectionCtrl = addCollection.getKey();
        this.addCollection = new Scene(addCollection.getValue());
        this.serverUtils = serverUtils;
        this.displayUtils = new DisplayUtils(noteOverviewCtrl);
        showNoteOverview();
        primaryStage.show();

        displayUtils.showWelcomeMessage();

        primaryStage.setOnCloseRequest(_ -> noteOverviewCtrl.saveSelectedNoteContent());
        serverUtils.removeTag(2L);

    }

    public void showNoteOverview(){
        primaryStage.setTitle("NetNote");
        primaryStage.setScene(noteOverview);
        noteOverviewCtrl.refresh();
    }

    public void showAddNote(long collectionId){
        addNoteStage = new Stage();
        addNoteStage.setTitle("Add New Note");
        addNoteStage.setScene(addNote);

        if (collectionId == 0){
            addNoteCtrl.setCollectionTitle(noteOverviewCtrl.getDefaultCollectionName(), collectionId);
        }else {
            addNoteCtrl.setCollectionTitle(serverUtils.getNoteCollectionById(collectionId).getCollectionName(),
                    collectionId);
        }

        addNoteStage.show();
    }

    public void showEditTitle(Note selectedNote){
        editTitleCtrl.setSelectedNote(selectedNote);
        editTitleStage = new Stage();
        editTitleStage.setTitle("Edit note title");
        editTitleStage.setScene(editTitle);
        editTitleStage.show();
    }

    public void closeEditTitle(long id){
        editTitleStage.close();
        addNoteStage = null;
        if(id != -1) noteOverviewCtrl.showNoteClicked(id);
    }

    public void closeAddNote(long id){
        addNoteStage.close();
        addNoteStage = null;
        if(id != -1) noteOverviewCtrl.showNoteClicked(id);
    }

    public void showCollectionOverview() {
        collectionOverviewStage = new Stage();
        collectionOverviewStage.setTitle("Edit Collections");
        collectionOverviewStage.setScene(collectionOverview);
        collectionOverviewStage.show();
        collectionOverviewCtrl.refresh();
    }

    public void closeCollectionOverview(){
        collectionOverviewStage.close();
        collectionOverviewStage = null;
    }

    public void showAddCollection(){
        addCollectionStage = new Stage();
        addCollectionStage.setTitle("Add New Collection");
        addCollectionStage.setScene(addCollection);
        addCollectionStage.show();
    }

    public void closeAddCollection(long id) {
        addCollectionStage.close();
        addCollectionStage = null;
        if (id != -1) collectionOverviewCtrl.displayCollection(serverUtils.getNoteCollectionById(id));
    }

    public void refreshOverview(){
        noteOverviewCtrl.refresh();
    }

    public void refreshCollectionOverview() {
        collectionOverviewCtrl.refresh();
    }

    public String getDefaultCollectionName() {
        return noteOverviewCtrl.getDefaultCollectionName();
    }

    public void setDefaultCollectionName(String defaultCollectionName) {
        noteOverviewCtrl.setDefaultCollectionName(defaultCollectionName);
    }

    public void loadNoteContent(String content) {
        displayUtils.displayNoteContent(content);
    }
    public void loadNoteTitle(String title) {
        displayUtils.displayNoteTitle(title);
    }
}