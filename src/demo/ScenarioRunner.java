package demo;

import app.Main;
import Singleton.AuditLog;
import Singleton.Inventory;
import Adapter.AmanJsonAdapter;
import Adapter.AmanJsonFile;
import Adapter.TybaJsonAdapter;
import Adapter.TybaJsonFile;
import Adapter.StandardDonationSource;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import Builder.AidKitBuilder;
import Builder.KitSummaryBuilder;
import Builder.director;
import model.AidKit;
import model.Allocation;
import model.Delivery;
import model.Donation;
import model.DonationRecord;
import model.Message;
import Factory.Partner;
import Factory.ReliefRequest;
import proxy.ReliefService;
import storage.DataStore;

public class ScenarioRunner {

    static DataStore store;
    static Inventory inventory;

    public static void main(String[] args) {
        System.out.println(Main.notice);
        File folder = new File("data/demo");
        if (folder.exists()) {
            for (File f : folder.listFiles()) {
                f.delete();
            }
        }
        store = new DataStore("data/demo", "data/import");
        inventory = Inventory.getinstance();

        singleton();
        proxy();
        adapter();
        builder();
        factorymethod();
        chain();
        observer();
        strategy();
        command();

        System.out.println();
        System.out.println("All scenarios finished. Demo data saved in data/demo.");
    }

    static ReliefService login(String username, String password) {
        ReliefService service = Main.login(store, username, password);
        if (service == null) {
            System.out.println("login failed for " + username);
        } else {
            System.out.println("logged in: " + username);
        }
        return service;
    }

    static void header(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    static void singleton() {
        header("Singleton: one Inventory and one AuditLog");
        Inventory a = Inventory.getinstance();
        Inventory b = Inventory.getinstance();
        System.out.println("Inventory.getinstance() twice gives the same object: " + (a == b));
        AuditLog first = AuditLog.getinstance();
        AuditLog second = AuditLog.getinstance();
        System.out.println("AuditLog.getinstance() twice gives the same object: " + (first == second));
        System.out.println("shared stock: " + a.supplynames().size() + " supply items, " + a.kitnames().size() + " kit types");
        System.out.println("Food Kits available seen through b: " + b.getavailable("Food Kit"));
        first.log("system", "demo started");
        System.out.println("audit log lines so far: " + second.readall().size());
    }

    static void proxy() {
        header("Proxy: role checks in SecureReliefService");
        login("coord", "wrong");
        ReliefService partner = login("partner", "partner123");
        try {
            partner.runallocation("fifo");
        } catch (SecurityException e) {
            System.out.println("partner runs allocation -> " + e.getMessage());
        }
        System.out.println("partner views own requests -> " + partner.viewrequests().size() + " requests");
        ReliefService volunteer = login("vol", "vol123");
        try {
            volunteer.recorddonation("Hassan Family Trust", "Rice", 10, "2027-06-30");
        } catch (SecurityException e) {
            System.out.println("volunteer records a donation -> " + e.getMessage());
        }
        ReliefService donor = login("donor", "donor123");
        Donation d = donor.recorddonation("Hassan Family Trust", "Rice", 10, "2027-06-30");
        System.out.println("donor records own donation -> allowed: " + d);
        try {
            donor.recorddonation("Shubra Neighbors Fund", "Rice", 5, "2027-06-30");
        } catch (SecurityException e) {
            System.out.println("donor records for someone else -> " + e.getMessage());
        }
        System.out.println("donor sees own donations -> " + donor.viewdonations().size());
        ReliefService coord = login("coord", "coord123");
        List<String> log = coord.viewauditlog();
        System.out.println("coordinator reads the audit log, last 3 lines:");
        for (int i = Math.max(0, log.size() - 3); i < log.size(); i++) {
            System.out.println("  " + log.get(i));
        }
    }

    static void adapter() {
        header("Adapter: partner donation files");
        StandardDonationSource standard = new StandardDonationSource("data/demo/donations.csv");
        List<DonationRecord> own = standard.readdonations();
        System.out.println("StandardDonationSource reads the app's own file: " + own.size() + " records, first: " + own.get(0));
        AmanJsonFile amanfile = new AmanJsonFile("data/import/aman_donations.json");
        System.out.println("Aman raw JSON (different format): " + firstobject(amanfile.readjson()));
        AmanJsonAdapter amanadapter = new AmanJsonAdapter(amanfile);
        System.out.println("same object through AmanJsonAdapter: " + amanadapter.readdonations().get(0));
        TybaJsonFile tybafile = new TybaJsonFile("data/import/tyba_donations.json");
        System.out.println("Tyba raw JSON (other field names): " + firstobject(tybafile.readjson()));
        TybaJsonAdapter tybaadapter = new TybaJsonAdapter(tybafile);
        System.out.println("same object through TybaJsonAdapter: " + tybaadapter.readdonations().get(0));
        ReliefService ware = login("ware", "ware123");
        System.out.println("Toothpaste before import: " + inventory.getsupply("Toothpaste") + ", Infant Formula: " + inventory.getsupply("Infant Formula"));
        List<Donation> aman = ware.importdonations("aman");
        List<Donation> tyba = ware.importdonations("tyba");
        System.out.println("imported " + aman.size() + " Aman and " + tyba.size() + " Tyba donations:");
        for (Donation d : aman) {
            System.out.println("  " + d);
        }
        for (Donation d : tyba) {
            System.out.println("  " + d);
        }
        System.out.println("Toothpaste after import: " + inventory.getsupply("Toothpaste") + ", Infant Formula: " + inventory.getsupply("Infant Formula")
                + ", new items Lentils: " + inventory.getsupply("Lentils") + ", Hand Sanitizer: " + inventory.getsupply("Hand Sanitizer"));
    }

    static String firstobject(String json) {
        int start = json.indexOf("{");
        int end = json.indexOf("}");
        return json.substring(start, end + 1);
    }

    static void builder() {
        header("Builder: aid kits");
        AidKitBuilder kitbuilder = new AidKitBuilder();
        director.hygienekit(kitbuilder);
        AidKit kit = kitbuilder.build();
        KitSummaryBuilder summarybuilder = new KitSummaryBuilder();
        director.hygienekit(summarybuilder);
        String summary = summarybuilder.build();
        System.out.println("same steps, AidKitBuilder gives an object: " + kit);
        System.out.println("same steps, KitSummaryBuilder gives a preview: " + summary);
        ReliefService ware = login("ware", "ware123");
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("Infant Formula", 2);
        items.put("Soap", 1);
        items.put("Hand Sanitizer", 1);
        AidKit custom = ware.definekit("Baby Care Kit", "hygiene", items, "for families with infants");
        System.out.println("custom kit defined step by step: " + custom);
        System.out.println("before: Hygiene Kits " + inventory.getkitstock("Hygiene Kit") + ", Soap " + inventory.getsupply("Soap")
                + ", Toothpaste " + inventory.getsupply("Toothpaste") + ", Sanitary Pads " + inventory.getsupply("Sanitary Pads"));
        int built = ware.buildkits("Hygiene Kit", 4);
        System.out.println("warehouse builds " + built + " Hygiene Kits");
        System.out.println("after:  Hygiene Kits " + inventory.getkitstock("Hygiene Kit") + ", Soap " + inventory.getsupply("Soap")
                + ", Toothpaste " + inventory.getsupply("Toothpaste") + ", Sanitary Pads " + inventory.getsupply("Sanitary Pads"));
        int babies = ware.buildkits("Baby Care Kit", 50);
        System.out.println("asked for 50 Baby Care Kits, supplies allowed only " + babies);
    }

    static void factorymethod() {
        header("Factory Method: partners create requests");
        Partner northside = store.findpartner("Nile Food Bank");
        Partner lakeview = store.findpartner("Cairo Emergency Shelter");
        String[] types = {"food", "hygiene", "shelter"};
        for (String type : types) {
            ReliefRequest r = northside.createrequest(type, 5, "demo");
            System.out.println(northside.getname() + " (" + northside.kind() + ") createrequest(" + type + ") -> "
                    + r.getClass().getSimpleName() + ", urgency " + r.geturgency() + ", needs " + r.requiredkit());
        }
        for (String type : types) {
            ReliefRequest r = lakeview.createrequest(type, 5, "demo");
            System.out.println(lakeview.getname() + " (" + lakeview.kind() + ") createrequest(" + type + ") -> "
                    + r.getClass().getSimpleName() + ", urgency " + r.geturgency() + ", needs " + r.requiredkit());
        }
        try {
            northside.createrequest("medicine", 5, "demo");
        } catch (IllegalArgumentException e) {
            System.out.println("createrequest(medicine) -> IllegalArgumentException, unknown type");
        }
    }

    static void chain() {
        header("Chain of Responsibility: request verification");
        ReliefService partner = login("partner", "partner123");
        show(partner.submitrequest("Nile Food Bank", "food", 0, "school lunches"));
        show(partner.submitrequest("Nile Food Bank", "food", 15, "school lunches"));
        show(partner.submitrequest("Nile Food Bank", "shelter", 100, "new shelter wing"));
        ReliefRequest wait1 = partner.submitrequest("Nile Food Bank", "shelter", 5, "winter outreach");
        show(wait1);
        ReliefService coord = login("coord", "coord123");
        ReliefRequest wait2 = coord.submitrequest("Cairo Emergency Shelter", "food", 15, "kitchen restock after flood");
        show(wait2);
        coord.reviewrequest("R4", true, "address verified");
        coord.reviewrequest(wait2.getid(), true, "flood confirmed");
        coord.reviewrequest(wait1.getid(), false, "shelter needs are covered by Cairo Emergency Shelter this month");
        System.out.println("after the coordinator reviewed:");
        for (ReliefRequest r : coord.viewrequests()) {
            System.out.println("  " + r);
        }
    }

    static void show(ReliefRequest r) {
        System.out.println("submitted -> " + r);
    }

    static void observer() {
        header("Observer: partner messages and shortage alerts");
        ReliefService partner = login("partner", "partner123");
        System.out.println("PartnerNotifier filled the Nile Food Bank inbox while the chain ran:");
        for (Message m : partner.viewnotifications()) {
            System.out.println("  " + m);
        }
        int start = store.getmessages().size();
        ReliefService ware = login("ware", "ware123");
        System.out.println("Tarp " + inventory.getsupply("Tarp") + ", Flashlight " + inventory.getsupply("Flashlight") + " before building shelter kits");
        int built = ware.buildkits("Shelter Kit", 6);
        System.out.println("warehouse builds " + built + " Shelter Kits -> Inventory notifies its observers");
        System.out.println("ShortageMonitor raised:");
        printfrom(start);
    }

    static void printfrom(int start) {
        List<Message> all = store.getmessages();
        for (int i = start; i < all.size(); i++) {
            System.out.println("  " + all.get(i));
        }
    }

    static void strategy() {
        header("Strategy: allocation rules");
        ReliefService coord = login("coord", "coord123");
        System.out.println("approved requests waiting:");
        for (ReliefRequest r : store.getboard().approved()) {
            System.out.println("  " + r.getid() + " " + r.getpartnername() + " " + r.getquantity() + " " + r.requiredkit()
                    + " [" + r.geturgency() + "] created " + r.getcreatedat());
        }
        System.out.println("available: Food " + inventory.getavailable("Food Kit") + ", Hygiene " + inventory.getavailable("Hygiene Kit")
                + ", Shelter " + inventory.getavailable("Shelter Kit"));
        String[] names = {"fifo", "urgency", "fairshare"};
        for (String name : names) {
            System.out.println("preview " + name + ":");
            for (Allocation a : coord.previewallocation(name)) {
                System.out.println("  " + a);
            }
        }
        System.out.println("after previews nothing is reserved: Food available " + inventory.getavailable("Food Kit"));
        int start = store.getmessages().size();
        List<Allocation> result = coord.runallocation("fairshare");
        System.out.println("coordinator runs fairshare for real:");
        for (Allocation a : result) {
            System.out.println("  " + a);
        }
        System.out.println("available now: Food " + inventory.getavailable("Food Kit") + ", Hygiene " + inventory.getavailable("Hygiene Kit")
                + ", Shelter " + inventory.getavailable("Shelter Kit"));
        List<Allocation> again = coord.runallocation("fifo");
        System.out.println("running again finds nothing left to allocate: " + again.size() + " allocations");
        System.out.println("messages raised by observers during allocation:");
        printfrom(start);
    }

    static void command() {
        header("Command: volunteer dispatch with cancel and retry");
        ReliefService coord = login("coord", "coord123");
        Allocation shelter = findallocation("R2");
        Allocation food = findallocation("R1");
        Delivery d2 = coord.createdelivery(shelter.getid());
        System.out.println("created " + d2);
        System.out.println(coord.assignvolunteer(d2.getid(), "V2"));
        System.out.println(coord.assignvolunteer(d2.getid(), "V1"));
        System.out.println(coord.schedulepickup(d2.getid(), "2026-12-19 09:00"));
        System.out.println(coord.canceldispatch());
        System.out.println("  now " + d2);
        System.out.println(coord.retrydispatch());
        System.out.println("  now " + d2);
        ReliefService vol = login("vol", "vol123");
        try {
            vol.confirmhandoff("D1");
        } catch (SecurityException e) {
            System.out.println("volunteer V1 confirms D1 -> " + e.getMessage());
        }
        System.out.println("volunteer V1 confirms own delivery -> " + vol.confirmhandoff(d2.getid()));
        System.out.println(coord.confirmhandoff("D1"));
        System.out.println(coord.canceldispatch());
        Delivery d3 = coord.createdelivery(food.getid());
        System.out.println("created " + d3);
        System.out.println(coord.assignvolunteer(d3.getid(), "V3"));
        System.out.println(coord.markfailed(d3.getid(), "road closed"));
        System.out.println("  now " + d3);
        System.out.println(coord.canceldispatch());
        System.out.println("  now " + d3);
        System.out.println(coord.schedulepickup(d3.getid(), "2026-12-20 11:00"));
        System.out.println(coord.confirmhandoff(d3.getid()));
        List<String> log = coord.viewauditlog();
        System.out.println("audit log, last 12 lines:");
        for (int i = Math.max(0, log.size() - 12); i < log.size(); i++) {
            System.out.println("  " + log.get(i));
        }
        System.out.println();
        System.out.print(coord.deliveryreport());
        System.out.print(coord.pendingreport());
        System.out.print(coord.inventoryreport());
        System.out.println("request status:");
        for (ReliefRequest r : coord.viewrequests()) {
            System.out.println("  " + r);
        }
    }

    static Allocation findallocation(String requestid) {
        for (Allocation a : store.getallocations()) {
            if (a.getrequestid().equals(requestid)) {
                return a;
            }
        }
        return null;
    }
}
