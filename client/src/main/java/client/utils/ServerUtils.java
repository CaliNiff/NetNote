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
import java.util.Arrays;
import java.util.List;

import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;

public class ServerUtils {

	private static final String SERVER = "http://localhost:8080/";

	public Note getNote(long id){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/{id}")
				.resolveTemplate("id", id)
				.request(APPLICATION_JSON)
				.get(Note.class);
	}

	public Note addNote(Note note){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER).path("api/notes")
				.request(APPLICATION_JSON)
				.post(Entity.entity(note, APPLICATION_JSON), Note.class);
	}

	public Note updateNote(long id, Note note){
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/notes/{id}")
				.resolveTemplate("id", id)
				.request(APPLICATION_JSON)
				.put(Entity.entity(note, APPLICATION_JSON), Note.class);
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
	public List<NoteSummary> getNoteSummaries() {
		return Arrays.asList(
				ClientBuilder.newClient(new ClientConfig())
						.target(SERVER)
						.path("api/notes/title-and-id")
						.request(MediaType.APPLICATION_JSON)
						.get(NoteSummary[].class)
		);
	}

	public List<NoteCollection> searchCollections(String query) {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection/{query}")
				.resolveTemplate("query", query)
				.request(APPLICATION_JSON)
				.get(new GenericType<List<NoteCollection>>() {});
	}

	// TODO change for multiple collections -> non basic
	public NoteCollection getCollection() {
		return ClientBuilder.newClient(new ClientConfig())
				.target(SERVER)
				.path("api/collection")
				.request(APPLICATION_JSON)
				.get(NoteCollection.class);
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
}