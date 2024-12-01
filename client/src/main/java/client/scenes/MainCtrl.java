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

import client.MiscUtil;
import commons.Note;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.ArrayList;

public class MainCtrl {

    private Stage primaryStage;

    private NoteOverviewCtrl noteOverviewCtrl;
    private Scene noteOverview;

    public void initialize(Stage primaryStage, Pair<NoteOverviewCtrl, Parent> noteOverview) {
        this.primaryStage = primaryStage;
        this.noteOverviewCtrl = noteOverview.getKey();
        this.noteOverview = new Scene(noteOverview.getValue());

        showNoteOverview();
        primaryStage.show();

        Note hardCodedTestNote = new Note("hardCodedNote", "this is the first test note");
        loadNoteContent(hardCodedTestNote.getContent());
        loadNoteTitle(hardCodedTestNote.getTitle());
    }

    public void showNoteOverview(){
        primaryStage.setTitle("NetNote");
        primaryStage.setScene(noteOverview);
        noteOverviewCtrl.refresh();
    }

    public void loadNoteContent(String content) {
        noteOverviewCtrl.displayNoteContent(content);
    }
    public void loadNoteTitle(String title) {
        noteOverviewCtrl.displayNoteTitle(title);
    }

}