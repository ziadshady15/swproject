package Adapter;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.DonationRecord;

public class StandardDonationSource implements DonationSource {
    private String path;

    public StandardDonationSource(String path) {
        this.path = path;
    }

    @Override
    public List<DonationRecord> readdonations() {
        List<DonationRecord> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split(",", -1);
                records.add(new DonationRecord(p[1], p[2], Integer.parseInt(p[3]), p[4], p[5], p[6]));
            }
        } catch (IOException e) {
            System.out.println("could not read " + path);
        }
        return records;
    }
}
