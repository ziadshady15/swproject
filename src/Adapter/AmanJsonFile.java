package Adapter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class AmanJsonFile {
    private String path;

    public AmanJsonFile(String path) {
        this.path = path;
    }

    public String readjson() {
        try {
            return new String(Files.readAllBytes(Paths.get(path)));
        } catch (IOException e) {
            System.out.println("could not read " + path);
            return "[]";
        }
    }
}
