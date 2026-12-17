package Adapter;

import java.util.ArrayList;
import java.util.List;
import model.DonationRecord;

public class GreenAidCsvAdapter implements DonationSource {
    private GreenAidCsvFile greenaidfile;

    public GreenAidCsvAdapter(GreenAidCsvFile greenaidfile) {
        this.greenaidfile = greenaidfile;
    }

    @Override
    public List<DonationRecord> readdonations() {
        List<DonationRecord> records = new ArrayList<>();
        for (String line : greenaidfile.readlines()) {
            String[] p = line.split(";");
            String item = p[0].trim();
            int quantity = Integer.parseInt(p[1].trim());
            String expiry = todate(p[2].trim());
            String donor = p[3].trim();
            String received = todate(p[4].trim());
            records.add(new DonationRecord(donor, item, quantity, expiry, received, "GreenAid"));
        }
        return records;
    }

    private String todate(String date) {
        if (date.isEmpty() || date.equals("-")) {
            return "none";
        }
        String[] p = date.split("/");
        return p[2] + "-" + p[1] + "-" + p[0];
    }
}
