package client.utils;

import client.scenes.EditTitleCtrl;
import client.scenes.MainCtrl;
import client.utils.ServerUtils;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class EditTitleCtrlTest {

    private EditTitleCtrl editTitleCtrl;
    private MainCtrl mainCtrlMock;
    private ServerUtils serverUtilsMock;
    private TextField noteTitle;

    @BeforeEach
    void setUp() {
        // Mocking dependencies
        mainCtrlMock = mock(MainCtrl.class);
        serverUtilsMock = mock(ServerUtils.class);
        noteTitle = new TextField();

        // Create instance of EditTitleCtrl with mocked dependencies
        editTitleCtrl = new EditTitleCtrl(mainCtrlMock, serverUtilsMock);
        editTitleCtrl.setNoteTitle(noteTitle);
    }

    @Test
    void testInitialize_whenCurrentNoteIsNotNull_setsTitle() {
        Note currentNote = new Note();
        currentNote.setTitle("Test Title");
        when(mainCtrlMock.getCurrentNote()).thenReturn(currentNote);

        editTitleCtrl.initialize();

        assertEquals("Test Title", noteTitle.getText());
    }

    @Test
    void testCancel_whenConfirmationIsAccepted_closesEditTitle() {
        // Arrange
        when(mainCtrlMock.getCurrentNote()).thenReturn(new Note());
        Alert alertMock = mock(Alert.class);
        ButtonType buttonTypeMock = mock(ButtonType.class);
        when(alertMock.showAndWait()).thenReturn(java.util.Optional.of(buttonTypeMock));
        when(buttonTypeMock.equals(ButtonType.OK)).thenReturn(true);

        // Act
        editTitleCtrl.cancel();

        // Assert
        verify(mainCtrlMock, times(1)).closeEditTitle();
    }

    @Test
    void testEdit_whenTitleIsChanged_updatesServer() {
        // Arrange
        Note currentNote = new Note();
        currentNote.setId(1L);  // Assume a valid note ID
        when(mainCtrlMock.getCurrentNote()).thenReturn(currentNote);
        noteTitle.setText("Updated Title");

        // Act
        editTitleCtrl.edit();

        // Assert
        verify(serverUtilsMock, times(1)).getNote(1L);  // Verify note retrieval
        assertEquals("Updated Title", currentNote.getTitle());  // Title should be updated
        verify(mainCtrlMock, times(1)).closeEditTitle();
        verify(mainCtrlMock, times(1)).refreshOverview();
    }

    @Test
    void testGetTitle_whenCurrentNoteIsNotNull_returnsTitle() {
        // Arrange
        Note currentNote = new Note();
        currentNote.setTitle("Sample Title");
        when(mainCtrlMock.getCurrentNote()).thenReturn(currentNote);

        // Act
        String result = editTitleCtrl.getTitle();

        // Assert
        assertEquals("Sample Title", result);
    }

    @Test
    void testGetTitle_whenCurrentNoteIsNull_returnsNull() {
        // Arrange
        when(mainCtrlMock.getCurrentNote()).thenReturn(null);

        // Act
        String result = editTitleCtrl.getTitle();

        // Assert
        assertNull(result);
    }
}
