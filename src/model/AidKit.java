package model;

import Singleton.Inventory;
import java.util.Map;

public class AidKit {
    private String name;
    private String category;
    private Map<String, Integer> items;
    private String notes;

    public AidKit(String name, String category, Map<String, Integer> items, String notes) {
        this.name = name;
        this.category = category;
        this.items = items;
        this.notes = notes;
    }

    public boolean canassemble(Inventory inv) {
        for (String item : items.keySet()) {
            if (inv.getsupply(item) < items.get(item)) {
                return false;
            }
        }
        return true;
    }

    public String getname() { return name; }
    public String getcategory() { return category; }
    public Map<String, Integer> getitems() { return items; }
    public String getnotes() { return notes; }

    public String itemstext() {
        String text = "";
        for (String item : items.keySet()) {
            if (!text.isEmpty()) {
                text = text + ";";
            }
            text = text + item + ":" + items.get(item);
        }
        return text;
    }

    public String toString() {
        return name + " [" + category + "] " + items;
    }
}
