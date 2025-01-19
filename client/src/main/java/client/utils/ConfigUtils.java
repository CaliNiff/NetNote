package client.utils;

import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigUtils {
    private static final String CSS_FILE_PATH = "client/src/main/resources/client/config/style.css";

    public static String readCss() {
        try{
            return Files.readString(Path.of(CSS_FILE_PATH));
        }
        catch (Exception e){
            return null;
        }

    }
}
