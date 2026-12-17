package Singleton;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AuditLog {

    private volatile static AuditLog auditlog;

    private String file = "data/auditlog.csv";

    private AuditLog() {
    }

    public static AuditLog getinstance() {
        if (auditlog != null) return auditlog;
        synchronized (AuditLog.class) { //if two threads call
            if (auditlog == null) {
                auditlog = new AuditLog();
            }
        }
        return auditlog;
    }

    public void setfile(String file) {
        this.file = file;
        if (!new File(file).exists()) {
            write("time,user,action", false);
        }
    }

    public void log(String user, String action) { //log the action
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        write(time + "," + user.replace(",", " ") + "," + action.replace(",", " "), true);
    }

    public List<String> readall() { //reads every log
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("could not read audit log: " + e.getMessage());
        }
        return lines;
    }

    private void write(String line, boolean append) {
        try (FileWriter writer = new FileWriter(file, append)) {
            writer.write(line + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("could not write audit log: " + e.getMessage());
        }
    }
}
