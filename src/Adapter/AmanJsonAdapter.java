package Adapter;

import java.util.ArrayList;
import java.util.List;
import model.DonationRecord;

public class AmanJsonAdapter implements DonationSource {
    private AmanJsonFile amanfile;

    public AmanJsonAdapter(AmanJsonFile amanfile) {
        this.amanfile = amanfile;
    }

    @Override
    public List<DonationRecord> readdonations() {
        List<DonationRecord> records = new ArrayList<>();
        String json = amanfile.readjson();
        String[] objects = json.split("}");
        for (String object : objects) {
            int start = object.indexOf("{");
            if (start < 0) {
                continue;
            }
            String body = object.substring(start + 1);
            String donor = value(body, "donor");
            String item = value(body, "item");
            int quantity = Integer.parseInt(value(body, "qty"));
            String expiry = todate(value(body, "expires"));
            String received = todate(value(body, "received"));
            records.add(new DonationRecord(donor, item, quantity, expiry, received, "Aman"));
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
