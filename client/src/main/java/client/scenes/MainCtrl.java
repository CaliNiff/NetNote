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

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class MainCtrl {

    private Stage primaryStage;
    private Stage addNoteStage;

    private NoteOverviewCtrl noteOverviewCtrl;
    private Scene noteOverview;

    private AddNoteCtrl addNoteCtrl;
    private Scene addNote;

    public void initialize(Stage primaryStage,
                           Pair<NoteOverviewCtrl, Parent> noteOverview,
                           Pair<AddNoteCtrl, Parent> addNote) {
        this.primaryStage = primaryStage;
        this.noteOverviewCtrl = noteOverview.getKey();
        this.noteOverview = new Scene(noteOverview.getValue());
        this.addNoteCtrl = addNote.getKey();
        this.addNote = new Scene(addNote.getValue());

        showNoteOverview();
        primaryStage.show();

        noteOverviewCtrl.showWelcomeMessage();

        primaryStage.setOnCloseRequest(event -> {
            noteOverviewCtrl.saveSelectedNoteContent();
        });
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

    public void closeAddNote(long id){
        addNoteStage.close();
        addNoteStage = null;
        if(id != -1) noteOverviewCtrl.showNoteClicked(id);
    }

    public void refreshOverview(){
        noteOverviewCtrl.refresh();
    }
}