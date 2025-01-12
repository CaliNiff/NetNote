package client.utils;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.ConnectException;
import java.nio.file.Paths;
import java.rmi.server.ExportException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import commons.EmbeddedFile;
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

public class FileUtils {

    private static final String SERVER = "http://localhost:8080/";
    private static final String downloadPath = System.getProperty("user.home") + "/Downloads";

    public void uploadFile(EmbeddedFile file, long noteID){
        try {
            ClientBuilder.newClient(new ClientConfig())
                    .target(SERVER)
                    .path("api/files/{noteID}")
                    .resolveTemplate("noteID", noteID)
                    .request(APPLICATION_JSON)
                    .post(Entity.entity(file, MediaType.APPLICATION_JSON), EmbeddedFile.class);
        } catch (Exception e){
            System.out.println("Sorry, couldn't upload file");
        }
    }

    public void deleteFile(EmbeddedFile file, long noteID){
        try {
            ClientBuilder.newClient(new ClientConfig())
                    .target(SERVER)
                    .path("api/files/delete/{noteID}/{fileID}")
                    .resolveTemplate("noteID", noteID)
                    .resolveTemplate("fileID", file.getId())
                    .request(APPLICATION_JSON)
                    .delete();
        } catch (Exception e){
            System.out.println("Sorry, couldn't delete file");
        }
    }

    public void downloadFile(long noteID, EmbeddedFile file){
        Response response = ClientBuilder.newClient(new ClientConfig())
                .target(SERVER)
                .path("api/files/get/{noteID}/{fileID}")
                .resolveTemplate("noteID", noteID)
                .resolveTemplate("fileID", file.getId())
                .request(MediaType.APPLICATION_OCTET_STREAM)
                .get();

        // Save the file locally
        byte[] fileContent = response.readEntity(byte[].class);
        File outputFile = new File(downloadPath, file.getFileName() + file.getFileType());
        try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {
            outputStream.write(fileContent);
        } catch (Exception e) {
            System.out.print("Couldn't save the file you requested");
        }

    }

    public void changeFileName(EmbeddedFile file, long noteID, String newName){
        try {
            ClientBuilder.newClient(new ClientConfig())
                    .target(SERVER)
                    .path("api/files/name/{noteID}/{fileID}")
                    .resolveTemplate("noteID", noteID)
                    .resolveTemplate("fileID", file.getId())
                    .request(APPLICATION_JSON)
                    .put(Entity.entity(newName, MediaType.APPLICATION_JSON), Note.class);
        } catch (Exception e){
            System.out.println("Sorry, couldn't delete file");
        }
    }
}
