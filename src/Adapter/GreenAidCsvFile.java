package Adapter;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GreenAidCsvFile {
    private String path;

    public GreenAidCsvFile(String path) {
        this.path = path;
    }

    public List<String> readlines() {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("could not read " + path);
        }
        return lines;
    }
}
