package client.utils;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.ConnectException;
import java.nio.file.Files;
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
import org.springframework.web.multipart.MultipartFile;

public class FileUtils {

    private static final String SERVER = "http://localhost:8080/";
    private static final String downloadPath = System.getProperty("user.home") + "/Downloads";

    public void uploadFile(File file, long noteID){

        String name = file.getName();
        String extension = "";
        int lastDotIndex = name.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < name.length() - 1) {
            extension = name.substring(lastDotIndex + 1);
        }
        name = (lastDotIndex > 0) ? name.substring(0, lastDotIndex) : name;

        try {
            Response s = ClientBuilder.newClient(new ClientConfig())
                    .target(SERVER)
                    .path("api/files/upload/{noteID}/{name}/{extension}")
                    .resolveTemplate("noteID", noteID)
                    .resolveTemplate("name", name)
                    .resolveTemplate("extension", extension)
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.entity(Files.readAllBytes(file.toPath()), MediaType.APPLICATION_OCTET_STREAM));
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
        System.out.println(fileContent.length);
        File outputFile = new File(downloadPath, file.getFileName() + "." + file.getFileType());
        try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {
            outputStream.write(fileContent);
            System.out.println("The file was downloaded");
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
                    .put(Entity.entity(newName, MediaType.TEXT_PLAIN), Note.class);
        } catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
