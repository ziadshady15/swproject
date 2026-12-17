package storage;

import Singleton.AuditLog;
import Singleton.Inventory;
import Adapter.StandardDonationSource;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import Builder.AidKitBuilder;
import Builder.director;
import model.AidKit;
import model.Allocation;
import model.Delivery;
import model.Donation;
import model.DonationRecord;
import model.Message;
import model.User;
import model.Volunteer;
import observer.PartnerNotifier;
import observer.ShortageMonitor;
import Factory.EmergencyPartner;
import Factory.Partner;
import Factory.ReliefRequest;
import Factory.RequestBoard;

public class DataStore {
    private final String folder;
    private final String importfolder;
    private final List<User> users = new ArrayList<>();
    private final List<Partner> partners = new ArrayList<>();
    private final List<Volunteer> volunteers = new ArrayList<>();
    private final List<Donation> donations = new ArrayList<>();
    private final List<AidKit> kits = new ArrayList<>();
    private final List<Allocation> allocations = new ArrayList<>();
    private final List<Delivery> deliveries = new ArrayList<>();
    private final List<Message> messages = new ArrayList<>();
    private final Map<String, Integer> counters = new HashMap<>();
    private final RequestBoard board = new RequestBoard();
    private final Inventory inventory = Inventory.getinstance();

    public DataStore(String folder, String importfolder) {
        this.folder = folder;
        this.importfolder = importfolder;
        new File(folder).mkdirs();
        AuditLog.getinstance().setfile(folder + "/auditlog.csv");
        inventory.clear();
        loadusers();
        loadpartners();
        loadvolunteers();
        loadinventory();
        loadkits();
        loaddonations();
        loadrequests();
        loadallocations();
        loaddeliveries();
        loadnotifications();
        new ShortageMonitor(inventory, this);
        new PartnerNotifier(board, this);
    }

    public User login(String username, String password) { //Handles login
        for (User u : users) {
            if (u.getusername().equals(username) && u.checkpassword(password)) {
                return u;
            }
        }
        return null;
    }

    public String newid(String prefix) {
        int number = counters.getOrDefault(prefix, 0) + 1;
        counters.put(prefix, number);
        return prefix + number;
    }

    private void track(String prefix, String id) {
        int number = Integer.parseInt(id.substring(prefix.length()));
        if (number > counters.getOrDefault(prefix, 0)) {
            counters.put(prefix, number);
        }
    }

    public void addmessage(String to, String level, String text) {
        messages.add(new Message(newid("M"), to, level, text, now()));
    }

    public List<Message> inbox(User u) {
        List<Message> list = new ArrayList<>();
        for (Message m : messages) {
            String to = m.getto();
            if (to.equals(u.getusername()) || to.equals(u.getrole()) || (!u.getlink().isEmpty() && to.equals(u.getlink()))) {
                list.add(m);
            }
        }
        return list;
    }

    public Partner findpartner(String name) {
        for (Partner p : partners) {
            if (p.getname().equals(name)) {
                return p;
            }
        }
        return null;
    }

    public Volunteer findvolunteer(String id) {
        for (Volunteer v : volunteers) {
            if (v.getid().equals(id)) {
                return v;
            }
        }
        return null;
    }

    public AidKit findkit(String name) {
        for (AidKit k : kits) {
            if (k.getname().equals(name)) {
                return k;
            }
        }
        return null;
    }

    public Allocation findallocation(String id) {
        for (Allocation a : allocations) {
            if (a.getid().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public Delivery finddelivery(String id) {
        for (Delivery d : deliveries) {
            if (d.getid().equals(id)) {
                return d;
            }
        }
        return null;
    }

    public User finduser(String username) {
        for (User u : users) {
            if (u.getusername().equals(username)) {
                return u;
            }
        }
        return null;
    }

    public String getfolder() { return folder; }
    public String getimportfolder() { return importfolder; }
    public RequestBoard getboard() { return board; }
    public List<User> getusers() { return users; }
    public List<Partner> getpartners() { return partners; }
    public List<Volunteer> getvolunteers() { return volunteers; }
    public List<Donation> getdonations() { return donations; }
    public List<AidKit> getkits() { return kits; }
    public List<Allocation> getallocations() { return allocations; }
    public List<Delivery> getdeliveries() { return deliveries; }
    public List<Message> getmessages() { return messages; }

    public void save() {
        saveusers();
        savepartners();
        savevolunteers();
        saveinventory();
        savekits();
        savedonations();
        saverequests();
        saveallocations();
        savedeliveries();
        savenotifications();
    }

    private void loadusers() {
        if (!exists("users.csv")) {
            users.add(new User("coord", "coord123", "coordinator", "Mona Saber", ""));
            users.add(new User("review", "review123", "reviewer", "Karim Adel", ""));
            users.add(new User("ware", "ware123", "warehouse", "Huda Fathy", ""));
            users.add(new User("disp", "disp123", "dispatcher", "Omar Nabil", ""));
            users.add(new User("vol", "vol123", "volunteer", "Salma Ezz", "V1"));
            users.add(new User("partner", "partner123", "partner", "Tarek Hosny", "Northside Food Bank"));
            users.add(new User("donor", "donor123", "donor", "Laila Samir", "Cedar Family Trust"));
            saveusers();
            return;
        }
        for (String[] p : read("users.csv")) {
            users.add(new User(p[0], p[1], p[2], p[3], p[4]));
        }
    }

    private void saveusers() {
        List<String> rows = new ArrayList<>();
        for (User u : users) {
            rows.add(row(u.getusername(), u.getpassword(), u.getrole(), u.getname(), u.getlink()));
        }
        write("users.csv", "username,password,role,name,link", rows);
    }

    private void loadpartners() {
        if (!exists("partners.csv")) {
            partners.add(new Partner("Northside Food Bank", "northside@example.org", true, 60));
            partners.add(new Partner("Riverside Community Center", "riverside@example.org", true, 40));
            partners.add(new EmergencyPartner("Lakeview Emergency Shelter", "lakeview@example.org", true, 100));
            savepartners();
            return;
        }
        for (String[] p : read("partners.csv")) {
            boolean active = p[3].equals("true");
            int limit = Integer.parseInt(p[4]);
            if (p[2].equals("emergency")) {
                partners.add(new EmergencyPartner(p[0], p[1], active, limit));
            } else {
                partners.add(new Partner(p[0], p[1], active, limit));
            }
        }
    }

    private void savepartners() {
        List<String> rows = new ArrayList<>();
        for (Partner p : partners) {
            rows.add(row(p.getname(), p.getcontact(), p.kind(), "" + p.isactive(), "" + p.getmonthlylimit()));
        }
        write("partners.csv", "name,contact,kind,active,monthlylimit", rows);
    }

    private void loadvolunteers() {
        if (!exists("volunteers.csv")) {
            volunteers.add(new Volunteer("V1", "Salma Ezz", "Mon;Wed;Fri", false));
            volunteers.add(new Volunteer("V2", "Youssef Ali", "Tue;Thu", true));
            volunteers.add(new Volunteer("V3", "Nour Hassan", "Sat;Sun", false));
            volunteers.add(new Volunteer("V4", "Ahmed Fouad", "Mon;Tue;Wed", false));
            volunteers.add(new Volunteer("V5", "Dina Magdy", "Thu;Fri;Sat", false));
            savevolunteers();
        } else {
            for (String[] p : read("volunteers.csv")) {
                volunteers.add(new Volunteer(p[0], p[1], p[2], p[3].equals("true")));
            }
        }
        for (Volunteer v : volunteers) {
            track("V", v.getid());
        }
    }

    private void savevolunteers() {
        List<String> rows = new ArrayList<>();
        for (Volunteer v : volunteers) {
            rows.add(row(v.getid(), v.getname(), v.getdays(), "" + v.isbusy()));
        }
        write("volunteers.csv", "id,name,days,busy", rows);
    }

    private void loadinventory() {
        if (!exists("inventory.csv")) {
            inventory.loadsupply("Rice", 60, 20, "2027-06-30");
            inventory.loadsupply("Canned Beans", 120, 40, "2027-03-15");
            inventory.loadsupply("Water Bottle", 150, 60, "2027-01-05");
            inventory.loadsupply("Pasta", 50, 20, "2027-04-20");
            inventory.loadsupply("Soap", 45, 20, "2028-01-01");
            inventory.loadsupply("Toothpaste", 4, 20, "2026-12-29");
            inventory.loadsupply("Sanitary Pads", 35, 15, "2028-05-01");
            inventory.loadsupply("Blanket", 40, 15, "none");
            inventory.loadsupply("Tarp", 14, 10, "none");
            inventory.loadsupply("Sleeping Mat", 20, 8, "none");
            inventory.loadsupply("Flashlight", 9, 5, "none");
            inventory.loadsupply("Infant Formula", 3, 10, "2026-12-24");
            inventory.loadkit("Food Kit", 30, 10, 10);
            inventory.loadkit("Hygiene Kit", 6, 0, 10);
            inventory.loadkit("Shelter Kit", 12, 0, 5);
            saveinventory();
            return;
        }
        for (String[] p : read("inventory.csv")) {
            if (p[0].equals("supply")) {
                inventory.loadsupply(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[4]), p[5]);
            } else {
                inventory.loadkit(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]));
            }
        }
    }

    private void saveinventory() {
        List<String> rows = new ArrayList<>();
        for (String item : inventory.supplynames()) {
            rows.add(row("supply", item, "" + inventory.getsupply(item), "0", "" + inventory.getsupplymin(item), inventory.getexpiry(item)));
        }
        for (String kit : inventory.kitnames()) {
            rows.add(row("kit", kit, "" + inventory.getkitstock(kit), "" + inventory.getreserved(kit), "" + inventory.getkitmin(kit), "none"));
        }
        write("inventory.csv", "kind,name,stock,reserved,minimum,expiry", rows);
    }

    private void loadkits() {
        if (!exists("kits.csv")) {
            AidKitBuilder food = new AidKitBuilder();
            director.foodkit(food);
            kits.add(food.build());
            AidKitBuilder hygiene = new AidKitBuilder();
            director.hygienekit(hygiene);
            kits.add(hygiene.build());
            AidKitBuilder shelter = new AidKitBuilder();
            director.shelterkit(shelter);
            kits.add(shelter.build());
            savekits();
            return;
        }
        for (String[] p : read("kits.csv")) {
            AidKitBuilder builder = new AidKitBuilder();
            builder.setname(p[0]);
            builder.setcategory(p[1]);
            for (String pair : p[2].split(";")) {
                String[] parts = pair.split(":");
                builder.addsupply(parts[0], Integer.parseInt(parts[1]));
            }
            builder.setnotes(p[3]);
            kits.add(builder.build());
        }
    }

    private void savekits() {
        List<String> rows = new ArrayList<>();
        for (AidKit k : kits) {
            rows.add(row(k.getname(), k.getcategory(), k.itemstext(), k.getnotes()));
        }
        write("kits.csv", "name,category,items,notes", rows);
    }

    private void loaddonations() {
        if (!exists("donations.csv")) {
            donations.add(new Donation(newid("DN"), new DonationRecord("Cedar Family Trust", "Rice", 40, "2027-06-30", "2026-11-20", "manual")));
            donations.add(new Donation(newid("DN"), new DonationRecord("Maple Street Church", "Blanket", 25, "none", "2026-11-25", "manual")));
            donations.add(new Donation(newid("DN"), new DonationRecord("Cedar Family Trust", "Water Bottle", 100, "2027-01-05", "2026-12-02", "manual")));
            donations.add(new Donation(newid("DN"), new DonationRecord("Sunrise Bakery Co", "Pasta", 30, "2027-04-20", "2026-12-08", "manual")));
            savedonations();
            return;
        }
        StandardDonationSource source = new StandardDonationSource(folder + "/donations.csv");
        for (DonationRecord record : source.readdonations()) {
            donations.add(new Donation(newid("DN"), record));
        }
    }

    private void savedonations() {
        List<String> rows = new ArrayList<>();
        for (Donation d : donations) {
            rows.add(row(d.getid(), d.getdonor(), d.getitem(), "" + d.getquantity(), d.getexpiry(), d.getreceived(), d.getsource()));
        }
        write("donations.csv", "id,donor,item,quantity,expiry,received,source", rows);
    }

    private void loadrequests() {
        if (!exists("requests.csv")) {
            seedrequest("R1", "Northside Food Bank", "food", 20, "medium", "weekly family packs for 20 households", "approved", "2026-12-01 09:00:00", "", "approve", "ok");
            seedrequest("R2", "Lakeview Emergency Shelter", "shelter", 8, "high", "families displaced by the storm", "approved", "2026-12-03 14:30:00", "", "approve", "urgent and verified");
            seedrequest("R3", "Riverside Community Center", "hygiene", 10, "low", "winter hygiene drive", "approved", "2026-12-02 11:15:00", "", "approve", "ok");
            seedrequest("R4", "Riverside Community Center", "food", 15, "medium", "food for elderly residents", "under review", "2026-12-10 10:00:00", "", "", "");
            seedrequest("R5", "Northside Food Bank", "hygiene", 70, "low", "stock up for next quarter", "rejected", "2026-12-05 16:45:00", "monthly limit is 60 kits and 20 are already requested", "", "");
            seedrequest("R6", "Lakeview Emergency Shelter", "food", 10, "high", "shelter kitchen supplies", "allocated", "2026-11-28 08:20:00", "", "approve", "ok");
            saverequests();
            return;
        }
        for (String[] p : read("requests.csv")) {
            seedrequest(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4], p[5], p[6], p[7], p[8], p[9], p[10]);
        }
    }

    private void seedrequest(String id, String partnername, String type, int quantity, String urgency, String reason,
                             String status, String createdat, String rejectreason, String decision, String note) {
        Partner partner = findpartner(partnername);
        if (partner == null) {
            return;
        }
        ReliefRequest r = partner.createrequest(type, quantity, reason);
        r.setid(id);
        r.seturgency(urgency);
        r.setstatus(status);
        r.setcreatedat(createdat);
        r.setrejectreason(rejectreason);
        r.setreview(decision, note);
        board.load(r);
    }

    private void saverequests() {
        List<String> rows = new ArrayList<>();
        for (ReliefRequest r : board.getall()) {
            rows.add(row(r.getid(), r.getpartnername(), r.gettype(), "" + r.getquantity(), r.geturgency(), r.getreason(),
                    r.getstatus(), r.getcreatedat(), r.getrejectreason(), r.getreviewdecision(), r.getreviewnote()));
        }
        write("requests.csv", "id,partner,type,quantity,urgency,reason,status,createdat,rejectreason,reviewdecision,reviewnote", rows);
    }

    private void loadallocations() {
        if (!exists("allocations.csv")) {
            allocations.add(new Allocation("A1", "R6", "Lakeview Emergency Shelter", "Food Kit", 10, 10, "fifo", "reserved"));
            saveallocations();
        } else {
            for (String[] p : read("allocations.csv")) {
                allocations.add(new Allocation(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), Integer.parseInt(p[5]), p[6], p[7]));
            }
        }
        for (Allocation a : allocations) {
            track("A", a.getid());
        }
    }

    private void saveallocations() {
        List<String> rows = new ArrayList<>();
        for (Allocation a : allocations) {
            rows.add(row(a.getid(), a.getrequestid(), a.getpartnername(), a.getkitname(), "" + a.getrequestedquantity(),
                    "" + a.getallocatedquantity(), a.getstrategy(), a.getstatus()));
        }
        write("allocations.csv", "id,requestid,partner,kit,requested,allocated,strategy,status", rows);
    }

    private void loaddeliveries() {
        if (!exists("deliveries.csv")) {
            deliveries.add(new Delivery("D1", findallocation("A1"), "V2", "2026-12-18 10:00", "scheduled", ""));
            savedeliveries();
        } else {
            for (String[] p : read("deliveries.csv")) {
                Allocation a = findallocation(p[1]);
                if (a != null) {
                    deliveries.add(new Delivery(p[0], a, p[2], p[3], p[4], p[5]));
                }
            }
        }
        for (Delivery d : deliveries) {
            track("D", d.getid());
        }
    }

    private void savedeliveries() {
        List<String> rows = new ArrayList<>();
        for (Delivery d : deliveries) {
            rows.add(row(d.getid(), d.getallocation().getid(), d.getvolunteer(), d.getpickuptime(), d.getstatus(), d.getnote()));
        }
        write("deliveries.csv", "id,allocationid,volunteer,pickuptime,status,note", rows);
    }

    private void loadnotifications() {
        if (!exists("notifications.csv")) {
            addmessage("warehouse", "warning", "shortage: Toothpaste available 4 (minimum 20)");
            addmessage("warehouse", "warning", "shortage: Infant Formula available 3 (minimum 10)");
            addmessage("warehouse", "warning", "shortage: Hygiene Kits available 6 (minimum 10)");
            addmessage("Northside Food Bank", "info", "request R5 (hygiene x70) is now rejected: monthly limit is 60 kits and 20 are already requested");
            addmessage("Lakeview Emergency Shelter", "info", "request R6 (food x10) is now allocated");
            savenotifications();
            return;
        }
        for (String[] p : read("notifications.csv")) {
            messages.add(new Message(p[0], p[1], p[2], p[3], p[4]));
            track("M", p[0]);
        }
    }

    private void savenotifications() {
        List<String> rows = new ArrayList<>();
        for (Message m : messages) {
            rows.add(row(m.getid(), m.getto(), m.getlevel(), m.gettext(), m.gettime()));
        }
        write("notifications.csv", "id,to,level,text,time", rows);
    }

    private boolean exists(String name) {
        return new File(folder + "/" + name).exists();
    }

    private List<String[]> read(String name) {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(folder + "/" + name))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    rows.add(line.split(",", -1));
                }
            }
        } catch (IOException e) {
            System.out.println("could not read " + name + ": " + e.getMessage());
        }
        return rows;
    }

    private void write(String name, String header, List<String> rows) {
        try (FileWriter writer = new FileWriter(folder + "/" + name)) {
            writer.write(header + System.lineSeparator());
            for (String line : rows) {
                writer.write(line + System.lineSeparator());
            }
        } catch (IOException e) {
            System.out.println("could not write " + name + ": " + e.getMessage());
        }
    }

    private String row(String... values) {
        String line = "";
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                line = line + ",";
            }
            String value = values[i] == null ? "" : values[i];
            line = line + value.replace(",", " ").replace("\n", " ");
        }
        return line;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
