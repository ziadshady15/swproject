package Adapter;

import java.util.ArrayList;
import java.util.List;
import model.DonationRecord;

public class TybaJsonAdapter implements DonationSource {
    private TybaJsonFile tybafile;

    public TybaJsonAdapter(TybaJsonFile tybafile) {
        this.tybafile = tybafile;
    }

    @Override
    public List<DonationRecord> readdonations() {
        List<DonationRecord> records = new ArrayList<>();
        String json = tybafile.readjson();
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
            records.add(new DonationRecord(donor, item, quantity, expiry, received, "Tyba"));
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
