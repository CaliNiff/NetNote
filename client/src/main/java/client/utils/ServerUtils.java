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
package client.utils;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.net.ConnectException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import commons.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;

public class ServerUtils {

	private static final String SERVER = "http://localhost:8080/";

	public List<NoteSummary> getAllNoteSummaries() {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/summaries")
				.request(APPLICATION_JSON)
				.get(new GenericType<>() {
                });
	}

	public Note getNoteById(long id){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/{id}")
				.resolveTemplate("id", id)
				.request(APPLICATION_JSON)
				.get(Note.class);
	}
	public NoteCollection getNoteCollectionById(long collectionId) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection/{collectionId}")
				.resolveTemplate("collectionId", collectionId)
				.request(APPLICATION_JSON)
				.get(NoteCollection.class);
	}

	public List<Note> getNotesByCollectionId(long collectionId) {
		return getNoteCollectionById(collectionId).getNotes();
	}

	public Note addNote(Note note, long collectionId) {
		if (!collectionExists(collectionId)) {
			throw new IllegalArgumentException("Collection with ID " + collectionId + " does not exist.");
		}
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/{collectionId}")
				.resolveTemplate("collectionId", collectionId)
				.request(APPLICATION_JSON)
				.post(Entity.entity(note, APPLICATION_JSON), Note.class);
	}

	public Note updateNote(long id, Note note){
		Note serverNote = getNoteById(id);
		if (serverNote != null) {
			if (serverNote.getDate().before(note.getDate())) {
				return ClientBuilder.newClient(new ClientConfig())
						.target(SERVER)
						.path("api/notes/{id}")
						.resolveTemplate("id", id)
						.request(APPLICATION_JSON)
						.put(Entity.entity(note, APPLICATION_JSON), Note.class);
			}
		}
		return serverNote;
	}

	public void updateNoteTitle(long id, String title) {
		ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/{id}/title")
				.resolveTemplate("id", id)
				.request(MediaType.APPLICATION_JSON)
				.put(Entity.entity(title, MediaType.APPLICATION_JSON), Note.class);
	}

	public Note updateNoteContent(long id, Note note){
		Note serverNote = getNoteById(id);
		if (serverNote != null) {
			Date serverDate = serverNote.getDate();
			if (serverDate.before(note.getDate())) {
				serverNote.setContent(note.getContent());
				note = serverNote;
				return ClientBuilder.newClient(new ClientConfig())
						.target(SERVER)
						.path("api/notes/{id}")
						.resolveTemplate("id", id)
						.request(APPLICATION_JSON)
						.put(Entity.entity(note, APPLICATION_JSON), Note.class);
			}
		}
		return serverNote;
	}

	public NoteCollection updateNoteCollectionName(long id, String newName) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection/{id}/{name}")
				.resolveTemplate("id", id)
				.resolveTemplate("name", newName)
				.request(APPLICATION_JSON)
				.put(Entity.entity(newName, APPLICATION_JSON), NoteCollection.class);
	}

	/**
	 * Updates the collection to which a note belongs
	 */
	public Note updateNoteCollection(long noteId, long collectionId) {
		Note serverNote = getNoteById(noteId);
		if (serverNote != null) {
			serverNote.setNoteCollection(getNoteCollectionById(collectionId));
			return ClientBuilder.newClient(new ClientConfig())
					.target(SERVER)
					.path("api/notes/{noteId}/changeCollection")
					.resolveTemplate("noteId", noteId)
					.request(APPLICATION_JSON)
					.put(Entity.entity(collectionId, APPLICATION_JSON), Note.class);
		}
		return null;
	}



	public boolean deleteNote(long id) {
		Response response = ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/{id}")
				.resolveTemplate("id", id)
				.request(APPLICATION_JSON)
				.delete();

		return response.getStatus() == 200; // 200 OK means successful deletion
	}
	public List<NoteSummary> getNoteSummaries(long collectionId) {
		List<NoteSummary> summaries = ClientBuilder.newClient()
				.target(SERVER)
				.path("api/notes/titles_and_ids/{collectionId}")
				.resolveTemplate("collectionId", collectionId)
				.request(APPLICATION_JSON)
				.get(new GenericType<>() {
                });
		if (summaries == null) {
			return new ArrayList<>();
		}
		return summaries;
	}

	public NoteCollection getNoteCollectionByNoteId(long noteId){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/col/{noteId}")
				.resolveTemplate("noteId", noteId)
				.request(APPLICATION_JSON)
				.get(NoteCollection.class);
	}

	public List<NoteCollection> getAllCollections() {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection")
				.request(APPLICATION_JSON)
				.get(new GenericType<>() {
                });
	}

	public List<NoteCollection> getAllCollectionsByName(String query) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection/search")
				.queryParam("query", query)
				.request(APPLICATION_JSON)
				.get(new GenericType<>() {
                });
	}

	public long createCollection(String collectionTitle) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection/{title}")
				.resolveTemplate("title", collectionTitle)
				.request(APPLICATION_JSON)
				.post(Entity.text(""), Long.class);
	}

	public String deleteNoteCollection(long id) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection/{id}")
				.resolveTemplate("id", id)
				.request(APPLICATION_JSON)
				.delete(String.class);
	}

	public boolean collectionExists(long collectionId) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/collectionExists/{collectionId}")
				.resolveTemplate("collectionId", collectionId)
				.request(APPLICATION_JSON)
				.get(Boolean.class);
	}

	public boolean isServerAvailable() {
		try {
			ClientBuilder.newClient(new ClientConfig()) //
					.target(SERVER) //
					.request(APPLICATION_JSON) //
					.get();
		} catch (ProcessingException e) {
			if (e.getCause() instanceof ConnectException) {
				return false;
			}
		}
		return true;
	}

	public Tag addTag(Tag tag){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/tags")
				.request(APPLICATION_JSON)
				.post(Entity.entity(tag, APPLICATION_JSON), Tag.class);
	}

	public Response removeTag(Long noteId, String tagName) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/tags/{noteId}/{tagName}")
				.resolveTemplate("noteId", noteId)
				.resolveTemplate("tagName", tagName)
				.request(APPLICATION_JSON)
				.delete();
	}

	public Response removeTag(Long noteId) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/tags/{noteId}")
				.resolveTemplate("noteId", noteId)
				.request(APPLICATION_JSON)
				.delete();
	}

	public List<Tag> getTags(){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/tags")
				.request(APPLICATION_JSON)
				.get(new GenericType<List<Tag>>() {});
	}

	public void uploadFile(String name, EmbeddedFile file, long id){
		try {
			ClientBuilder.newClient(new ClientConfig())
					.target(SERVER)
					.path("api/notes/{id}/files")
					.request(APPLICATION_JSON)
					.post(Entity.entity(file, MediaType.APPLICATION_JSON), EmbeddedFile.class);
		} catch (Exception e){
			System.out.println("Sorry, couldn't upload file");
		}
	}

	public void deleteFile(long fileID, long id){
		try {
			ClientBuilder.newClient(new ClientConfig())
					.target(SERVER)
					.path("api/notes/{id}/files/{fileID}")
					.resolveTemplate("id", id)
					.resolveTemplate("fileID", fileID)
					.request(APPLICATION_JSON)
					.delete();
		} catch (Exception e){
			System.out.println("Sorry, couldn't delete file");
		}
	}

	public boolean checkDuplicateTitles (String title, NoteCollection collection){
		List<Note> noteList = collection.getNotes();
		return noteList.stream().anyMatch(note -> note.getTitle().equals(title));
	}

	public boolean checkDuplicateTitles (String title, Note note){
		List<Note> noteList = getNoteCollectionByNoteId(note.getId()).getNotes();
		return noteList.stream().anyMatch(newNote -> newNote.getTitle().equals(title));
	}

	public boolean syncNotesMetadata(List<Map<String, String>> notesMetadata) {
		return true;
	}

	public List<Note> getAllNotes() {
		return getAllCollections().stream().flatMap(b -> b.getNotes().stream()).toList();
	}
}