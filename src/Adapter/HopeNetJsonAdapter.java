package Adapter;

import java.util.ArrayList;
import java.util.List;
import model.DonationRecord;

public class HopeNetJsonAdapter implements DonationSource {
    private HopeNetJsonFile hopenetfile;

    public HopeNetJsonAdapter(HopeNetJsonFile hopenetfile) {
        this.hopenetfile = hopenetfile;
    }

    @Override
    public List<DonationRecord> readdonations() {
        List<DonationRecord> records = new ArrayList<>();
        String json = hopenetfile.readjson();
        String[] objects = json.split("}");
        for (String object : objects) {
            int start = object.indexOf("{");
            if (start < 0) {
                continue;
            }
            String body = object.substring(start + 1);
            String donor = value(body, "giver");
            String item = value(body, "product");
            int quantity = Integer.parseInt(value(body, "units"));
            String expiry = value(body, "bestBefore");
            String received = value(body, "arrived");
            if (expiry.isEmpty() || expiry.equals("null")) {
                expiry = "none";
            }
            records.add(new DonationRecord(donor, item, quantity, expiry, received, "HopeNet"));
        }
        return records;
    }

    private String value(String body, String key) {
        String[] fields = body.split(",");
        for (String field : fields) {
            String[] pair = field.split(":", 2);
            if (pair.length == 2 && clean(pair[0]).equals(key)) {
                return clean(pair[1]);
            }
        }
        return "";
    }

    private String clean(String text) {
        return text.replace("\"", "").trim();
    }
}
