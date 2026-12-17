package Builder;

import java.util.LinkedHashMap;
import java.util.Map;
import model.AidKit;

public class AidKitBuilder implements KitBuilder {

    private String name = "";
    private String category = "";
    private Map<String, Integer> items = new LinkedHashMap<>();
    private String notes = "";

    public void setname(String name) {
        this.name = name;
    }

    public void setcategory(String category) {
        this.category = category;
    }

    public void addsupply(String item, int quantity) {
        items.put(item, quantity);
    }

    public void setnotes(String notes) {
        this.notes = notes;
    }

    public AidKit build() {
        return new AidKit(name, category, items, notes);
    }
}
