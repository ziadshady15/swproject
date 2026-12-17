package observer;

import Singleton.Inventory;
import java.util.HashMap;
import java.util.Map;
import model.User;
import storage.DataStore;

public class ShortageMonitor implements Observer {
    private final Inventory inventory;
    private final DataStore store;
    private final Map<String, String> levels = new HashMap<>();

    public ShortageMonitor(Inventory inventory, DataStore store) {
        this.inventory = inventory;
        this.store = store;
        for (String kit : inventory.kitnames()) {
            levels.put(kit + "s", levelof(inventory.getavailable(kit), inventory.getkitmin(kit)));
        }
        for (String item : inventory.supplynames()) {
            levels.put(item, levelof(inventory.getsupply(item), inventory.getsupplymin(item)));
        }
        inventory.attach(this);
    }

    public void update() {
        for (String kit : inventory.kitnames()) {
            int amount = inventory.getavailable(kit);
            check(kit + "s", levelof(amount, inventory.getkitmin(kit)), amount, inventory.getkitmin(kit));
        }
        for (String item : inventory.supplynames()) {
            int amount = inventory.getsupply(item);
            check(item, levelof(amount, inventory.getsupplymin(item)), amount, inventory.getsupplymin(item));
        }
    }

    private String levelof(int amount, int minimum) {//gui
        if (amount <= 0) {
            return "critical";
        }
        if (amount < minimum) {
            return "warning";
        }
        return "ok";
    }

    private void check(String name, String level, int amount, int minimum) {
        String old = levels.get(name);
        levels.put(name, level);
        if (level.equals(old) || level.equals("ok")) {
            return;
        }
        String text = "shortage: " + name + " available " + amount + " (minimum " + minimum + ")";
        store.addmessage("warehouse", level, text);
        if (level.equals("critical")) {
            for (User u : store.getusers()) {
                if (u.getrole().equals("coordinator")) {
                    store.addmessage(u.getusername(), "critical", "escalated " + text);
                }
            }
        }
    }
}
