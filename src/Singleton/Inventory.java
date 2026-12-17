package Singleton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.AidKit;
import observer.Subject;

public class Inventory extends Subject {

    private volatile static Inventory inventory;

    private final Map<String, Integer> supplies = new LinkedHashMap<>();
    private final Map<String, Integer> supplymin = new HashMap<>();
    private final Map<String, String> expiry = new HashMap<>();
    private final Map<String, Integer> kits = new LinkedHashMap<>();
    private final Map<String, Integer> reserved = new HashMap<>();
    private final Map<String, Integer> kitmin = new HashMap<>();
    private final Map<String, Integer> previewreserved = new HashMap<>();
    private boolean preview = false;
    private String lastchange = "";

    private Inventory() {
    }

    public static Inventory getinstance() {
        if (inventory != null) return inventory;
        synchronized (Inventory.class) {
            if (inventory == null) {
                inventory = new Inventory();
            }
        }
        return inventory;
    }

    public void clear() {
        supplies.clear();
        supplymin.clear();
        expiry.clear();
        kits.clear();
        reserved.clear();
        kitmin.clear();
        previewreserved.clear();
        preview = false;
    }

    public void loadsupply(String item, int quantity, int minimum, String date) {
        supplies.put(item, quantity);
        supplymin.put(item, minimum);
        expiry.put(item, date);
    }

    public void loadkit(String kitname, int stock, int reservedcount, int minimum) {
        kits.put(kitname, stock);
        reserved.put(kitname, reservedcount);
        kitmin.put(kitname, minimum);
    }

    public void addsupply(String item, int quantity, String date) {
        if (!supplies.containsKey(item)) {
            supplies.put(item, 0);
            supplymin.put(item, 10);
            expiry.put(item, date);
        }
        supplies.put(item, supplies.get(item) + quantity);
        String old = expiry.get(item);
        if (old.equals("none") || (!date.equals("none") && date.compareTo(old) < 0)) {
            expiry.put(item, date);
        }
        lastchange = "donation: +" + quantity + " " + item;
        notifyobservers();
    }

    public int assemble(AidKit kit, int count) {
        int built = 0;
        while (built < count && kit.canassemble(this)) {
            for (String item : kit.getitems().keySet()) {
                supplies.put(item, supplies.get(item) - kit.getitems().get(item));
            }
            built++;
        }
        if (!kits.containsKey(kit.getname())) {
            loadkit(kit.getname(), 0, 0, 5);
        }
        kits.put(kit.getname(), kits.get(kit.getname()) + built);
        lastchange = "assembled " + built + " " + kit.getname();
        notifyobservers();
        return built;
    }

    public boolean reserve(String kitname, int quantity) {
        if (getavailable(kitname) < quantity) {
            return false;
        }
        if (preview) {
            previewreserved.put(kitname, previewreserved.getOrDefault(kitname, 0) + quantity);
            return true;
        }
        reserved.put(kitname, reserved.getOrDefault(kitname, 0) + quantity);
        lastchange = "reserved " + quantity + " " + kitname;
        notifyobservers();
        return true;
    }

    public void release(String kitname, int quantity) {
        reserved.put(kitname, reserved.getOrDefault(kitname, 0) - quantity);
        lastchange = "released " + quantity + " " + kitname;
        notifyobservers();
    }

    public void ship(String kitname, int quantity) {
        kits.put(kitname, kits.getOrDefault(kitname, 0) - quantity);
        reserved.put(kitname, reserved.getOrDefault(kitname, 0) - quantity);
        lastchange = "shipped " + quantity + " " + kitname;
        notifyobservers();
    }

    public void startpreview() {
        previewreserved.clear();
        preview = true;
    }

    public void endpreview() {
        previewreserved.clear();
        preview = false;
    }

    public int getavailable(String kitname) {
        return kits.getOrDefault(kitname, 0) - reserved.getOrDefault(kitname, 0) - previewreserved.getOrDefault(kitname, 0);
    }

    public int getsupply(String item) { return supplies.getOrDefault(item, 0); }
    public int getsupplymin(String item) { return supplymin.getOrDefault(item, 0); }
    public String getexpiry(String item) { return expiry.getOrDefault(item, "none"); }
    public int getkitstock(String kitname) { return kits.getOrDefault(kitname, 0); }
    public int getreserved(String kitname) { return reserved.getOrDefault(kitname, 0); }
    public int getkitmin(String kitname) { return kitmin.getOrDefault(kitname, 0); }
    public String getlastchange() { return lastchange; }

    public List<String> supplynames() {
        return new ArrayList<>(supplies.keySet());
    }

    public List<String> kitnames() {
        return new ArrayList<>(kits.keySet());
    }
}
