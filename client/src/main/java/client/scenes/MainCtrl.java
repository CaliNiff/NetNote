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
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class MainCtrl {

    private Stage primaryStage;
    private Stage addNoteStage;
    private Stage collectionOverviewStage;

    private NoteOverviewCtrl noteOverviewCtrl;
    private Scene noteOverview;

    private AddNoteCtrl addNoteCtrl;
    private Scene addNote;

    private CollectionOverviewCtrl collectionOverviewCtrl;
    private Scene collectionOverview;

    private ServerUtils serverUtils;

    public void initialize(Stage primaryStage,
                           Pair<NoteOverviewCtrl, Parent> noteOverview,
                           Pair<AddNoteCtrl, Parent> addNote,
                           Pair<CollectionOverviewCtrl, Parent> collectionOverview) {
        this.primaryStage = primaryStage;
        this.noteOverviewCtrl = noteOverview.getKey();
        this.noteOverview = new Scene(noteOverview.getValue());
        this.addNoteCtrl = addNote.getKey();
        this.addNote = new Scene(addNote.getValue());
        this.serverUtils = new ServerUtils();
        this.collectionOverviewCtrl = collectionOverview.getKey();
        this.collectionOverview = new Scene(collectionOverview.getValue());

        showNoteOverview();
        primaryStage.show();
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
            addNoteCtrl.setCollectionTitle("<default>", collectionId);
        }else {
            addNoteCtrl.setCollectionTitle(serverUtils.getNoteCollectionById(collectionId).getCollectionName(),
                    collectionId);
        }

        addNoteStage.show();
    }

    public void closeAddNote(){
        addNoteStage.close();
        addNoteStage = null;
    }

    public void showCollectionOverview() {
        collectionOverviewStage = new Stage();
        collectionOverviewStage.setTitle("Edit Collections");
        collectionOverviewStage.setScene(collectionOverview);
        collectionOverviewStage.show();
    }

    public void closeCollectionOverview(){
        collectionOverviewStage.close();
        collectionOverviewStage = null;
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

}