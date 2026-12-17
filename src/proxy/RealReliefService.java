package proxy;

import Strategy.AllocationManager;
import Strategy.AllocationStrategy;
import Strategy.FairShareStrategy;
import Strategy.FifoStrategy;
import Strategy.UrgencyFirstStrategy;
import Singleton.AuditLog;
import Singleton.Inventory;
import Command.AssignVolunteerCommand;
import Command.ConfirmHandoffCommand;
import Command.DispatchCommand;
import Command.DispatchManager;
import Command.MarkFailedCommand;
import Command.SchedulePickupCommand;
import Adapter.DonationSource;
import Adapter.GreenAidCsvAdapter;
import Adapter.GreenAidCsvFile;
import Adapter.HopeNetJsonAdapter;
import Adapter.HopeNetJsonFile;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import Builder.AidKitBuilder;
import model.AidKit;
import model.Allocation;
import model.Delivery;
import model.Donation;
import model.DonationRecord;
import model.Message;
import model.StockLine;
import observer.Observer;
import model.User;
import model.Volunteer;
import Factory.EmergencyPartner;
import Factory.Partner;
import Factory.ReliefRequest;
import Factory.RequestBoard;
import storage.DataStore;
import Chainofresponsibility.VerificationChain;

public class RealReliefService implements ReliefService {
    private final DataStore store;
    private final User user;
    private final Inventory inventory = Inventory.getinstance();
    private final RequestBoard board;
    private final VerificationChain chain;
    private final AllocationManager allocationmanager;
    private final DispatchManager dispatchmanager;

    public RealReliefService(DataStore store, User user) {
        this.store = store;
        this.user = user;
        this.board = store.getboard();
        this.chain = new VerificationChain(board, store.getpartners());
        this.allocationmanager = new AllocationManager(inventory, board);
        this.dispatchmanager = new DispatchManager(user.getusername());
        for (Partner p : store.getpartners()) {
            p.connect(board, chain);
        }
    }

    public Delivery finddelivery(String id) {
        return store.finddelivery(id);
    }

    @Override
    public ReliefRequest submitrequest(String partnername, String type, int quantity, String reason) {
        Partner partner = store.findpartner(partnername);
        if (partner == null) {
            throw new IllegalArgumentException("unknown partner: " + partnername);
        }
        ReliefRequest r;
        try {
            r = partner.submitrequest(type, quantity, reason);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown request type: " + type);
        }
        log("submit request " + r.getid() + " " + type + " x" + quantity + " for " + partnername + " -> " + r.getstatus());
        store.save();
        return r;
    }

    @Override
    public void reviewrequest(String requestid, boolean approve, String reason) {
        ReliefRequest r = board.find(requestid);
        if (r == null || !r.getstatus().equals("under review")) {
            throw new IllegalStateException("request " + requestid + " is not waiting for review");
        }
        r.setreview(approve ? "approve" : "reject", reason);
        chain.check(r);
        log("review request " + requestid + " -> " + r.getstatus());
        store.save();
    }

    @Override
    public List<Allocation> previewallocation(String strategy) {
        allocationmanager.setstrategy(pick(strategy));
        return allocationmanager.preview();
    }

    @Override
    public List<Allocation> runallocation(String strategy) {
        allocationmanager.setstrategy(pick(strategy));
        List<Allocation> result = allocationmanager.runallocation();
        for (Allocation a : result) {
            a.setid(store.newid("A"));
            store.getallocations().add(a);
        }
        log("run allocation " + strategy + " -> " + result.size() + " allocations");
        store.save();
        return result;
    }

    private AllocationStrategy pick(String name) {
        if (name.equals("fifo")) {
            return new FifoStrategy();
        } else if (name.equals("urgency")) {
            return new UrgencyFirstStrategy();
        } else if (name.equals("fairshare")) {
            return new FairShareStrategy();
        }
        throw new IllegalArgumentException("unknown strategy: " + name);
    }

    @Override
    public Delivery createdelivery(String allocationid) {
        Allocation a = store.findallocation(allocationid);
        if (a == null) {
            throw new IllegalArgumentException("unknown allocation: " + allocationid);
        }
        Delivery d = new Delivery(store.newid("D"), a, "", "", "new", "");
        store.getdeliveries().add(d);
        log("create delivery " + d.getid() + " for allocation " + allocationid);
        store.save();
        return d;
    }

    @Override
    public String assignvolunteer(String deliveryid, String volunteerid) {
        Delivery d = needdelivery(deliveryid);
        Volunteer v = store.findvolunteer(volunteerid);
        if (v == null) {
            return "unknown volunteer " + volunteerid;
        }
        if (v.isbusy()) {
            return "volunteer " + volunteerid + " is busy";
        }
        return run(new AssignVolunteerCommand(d, v));
    }

    @Override
    public String schedulepickup(String deliveryid, String time) {
        Delivery d = needdelivery(deliveryid);
        if (d.getvolunteer().isEmpty()) {
            return "assign a volunteer to " + deliveryid + " first";
        }
        return run(new SchedulePickupCommand(d, time));
    }

    @Override
    public String confirmhandoff(String deliveryid) {
        Delivery d = needdelivery(deliveryid);
        if (!d.getstatus().equals("scheduled")) {
            return deliveryid + " must be scheduled before handoff (now " + d.getstatus() + ")";
        }
        ReliefRequest r = board.find(d.getallocation().getrequestid());
        Volunteer v = store.findvolunteer(d.getvolunteer());
        return run(new ConfirmHandoffCommand(d, inventory, board, r, v));
    }

    @Override
    public String markfailed(String deliveryid, String reason) {
        Delivery d = needdelivery(deliveryid);
        if (d.getstatus().equals("delivered")) {
            return deliveryid + " is already delivered";
        }
        ReliefRequest r = board.find(d.getallocation().getrequestid());
        Volunteer v = store.findvolunteer(d.getvolunteer());
        return run(new MarkFailedCommand(d, board, r, v, reason));
    }

    @Override
    public String canceldispatch() {
        String result = dispatchmanager.cancel();
        store.save();
        return result;
    }

    @Override
    public String retrydispatch() {
        String result = dispatchmanager.retry();
        store.save();
        return result;
    }

    private String run(DispatchCommand c) {
        String result = dispatchmanager.run(c);
        store.save();
        return result;
    }

    private Delivery needdelivery(String id) {
        Delivery d = store.finddelivery(id);
        if (d == null) {
            throw new IllegalArgumentException("unknown delivery: " + id);
        }
        return d;
    }

    @Override
    public Donation recorddonation(String donor, String item, int quantity, String expiry) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be more than 0");
        }
        Donation d = keep(new DonationRecord(donor, item, quantity, expiry, LocalDate.now().toString(), "manual"));
        log("record donation " + d.getid() + ": " + quantity + " " + item + " from " + donor);
        store.save();
        return d;
    }

    @Override
    public List<Donation> importdonations(String partnerfile) {
        DonationSource source = sourcefor(partnerfile);
        List<Donation> added = new ArrayList<>();
        for (DonationRecord record : source.readdonations()) {
            added.add(keep(record));
        }
        log("import " + added.size() + " donations from " + partnerfile);
        store.save();
        return added;
    }

    private DonationSource sourcefor(String partnerfile) {
        if (partnerfile.equals("greenaid")) {
            return new GreenAidCsvAdapter(new GreenAidCsvFile(store.getimportfolder() + "/greenaid_donations.csv"));
        } else if (partnerfile.equals("hopenet")) {
            return new HopeNetJsonAdapter(new HopeNetJsonFile(store.getimportfolder() + "/hopenet_donations.json"));
        }
        throw new IllegalArgumentException("unknown partner file: " + partnerfile);
    }

    @Override
    public List<DonationRecord> previewimport(String partnerfile) {
        return sourcefor(partnerfile).readdonations();
    }

    private Donation keep(DonationRecord record) {
        Donation d = new Donation(store.newid("DN"), record);
        store.getdonations().add(d);
        inventory.addsupply(record.getitem(), record.getquantity(), record.getexpiry());
        return d;
    }

    @Override
    public AidKit definekit(String name, String category, Map<String, Integer> items, String notes) {
        AidKitBuilder builder = new AidKitBuilder();
        builder.setname(name);
        builder.setcategory(category);
        for (String item : items.keySet()) {
            builder.addsupply(item, items.get(item));
        }
        builder.setnotes(notes);
        AidKit kit = builder.build();
        AidKit old = store.findkit(name);
        if (old != null) {
            store.getkits().remove(old);
        }
        store.getkits().add(kit);
        log("define kit " + name);
        store.save();
        return kit;
    }

    @Override
    public int buildkits(String kitname, int count) {
        AidKit kit = store.findkit(kitname);
        if (kit == null) {
            throw new IllegalArgumentException("unknown kit: " + kitname);
        }
        int built = inventory.assemble(kit, count);
        log("build " + built + " of " + count + " " + kitname);
        store.save();
        return built;
    }

    @Override
    public void addpartner(String name, String contact, boolean emergency, int monthlylimit) {
        Partner p;
        if (emergency) {
            p = new EmergencyPartner(name, contact, true, monthlylimit);
        } else {
            p = new Partner(name, contact, true, monthlylimit);
        }
        p.connect(board, chain);
        store.getpartners().add(p);
        log("add partner " + name);
        store.save();
    }

    @Override
    public void setpartneractive(String name, boolean active) {
        Partner p = store.findpartner(name);
        if (p == null) {
            throw new IllegalArgumentException("unknown partner: " + name);
        }
        p.setactive(active);
        log("set partner " + name + " active=" + active);
        store.save();
    }

    @Override
    public void registervolunteer(String name, String days) {
        Volunteer v = new Volunteer(store.newid("V"), name, days, false);
        store.getvolunteers().add(v);
        log("register volunteer " + v.getid() + " " + name);
        store.save();
    }

    @Override
    public void assignrole(String username, String role) {
        User u = store.finduser(username);
        if (u == null) {
            throw new IllegalArgumentException("unknown user: " + username);
        }
        u.setrole(role);
        log("assign role " + role + " to " + username);
        store.save();
    }

    @Override
    public List<ReliefRequest> viewrequests() {
        if (user.getrole().equals("partner")) {
            return board.forpartner(user.getlink());
        }
        return board.getall();
    }

    @Override
    public List<Delivery> viewdeliveries() {
        List<Delivery> list = new ArrayList<>();
        for (Delivery d : store.getdeliveries()) {
            if (!user.getrole().equals("volunteer") || d.getvolunteer().equals(user.getlink())) {
                list.add(d);
            }
        }
        return list;
    }

    @Override
    public List<Donation> viewdonations() {
        List<Donation> list = new ArrayList<>();
        for (Donation d : store.getdonations()) {
            if (!user.getrole().equals("donor") || d.getdonor().equals(user.getlink())) {
                list.add(d);
            }
        }
        return list;
    }

    @Override
    public List<Message> viewnotifications() {
        return store.inbox(user);
    }

    @Override
    public String inventoryreport() {
        String soon = LocalDate.now().plusDays(30).toString();
        String text = "Supplies:\n";
        for (String item : inventory.supplynames()) {
            String flags = "";
            if (inventory.getsupply(item) < inventory.getsupplymin(item)) {
                flags = flags + " LOW";
            }
            String date = inventory.getexpiry(item);
            if (!date.equals("none") && date.compareTo(soon) <= 0) {
                flags = flags + " EXPIRES SOON";
            }
            text = text + "  " + item + ": " + inventory.getsupply(item) + " (min " + inventory.getsupplymin(item) + ", expires " + date + ")" + flags + "\n";
        }
        text = text + "Kits:\n";
        for (String kit : inventory.kitnames()) {
            text = text + "  " + kit + ": stock " + inventory.getkitstock(kit) + ", reserved " + inventory.getreserved(kit)
                    + ", available " + inventory.getavailable(kit) + " (min " + inventory.getkitmin(kit) + ")\n";
        }
        return text;
    }

    @Override
    public String pendingreport() {
        String text = "Pending needs:\n";
        for (ReliefRequest r : board.getall()) {
            String status = r.getstatus();
            if (status.equals("approved") || status.equals("under review") || status.equals("submitted")) {
                text = text + "  " + r.getid() + " " + r.getpartnername() + " needs " + r.getquantity() + " " + r.requiredkit() + " (" + status + ")\n";
            }
            if (status.equals("partial") || status.equals("partly delivered")) {
                int given = 0;
                for (Allocation a : store.getallocations()) {
                    if (a.getrequestid().equals(r.getid())) {
                        given = given + a.getallocatedquantity();
                    }
                }
                text = text + "  " + r.getid() + " " + r.getpartnername() + " still short " + (r.getquantity() - given) + " " + r.requiredkit() + " (" + status + ")\n";
            }
        }
        return text;
    }

    @Override
    public String deliveryreport() {
        String text = "Deliveries:\n";
        int delivered = 0;
        int failed = 0;
        int open = 0;
        for (Delivery d : store.getdeliveries()) {
            text = text + "  " + d + "\n";
            if (d.getstatus().equals("delivered")) {
                delivered++;
            } else if (d.getstatus().equals("failed")) {
                failed++;
            } else {
                open++;
            }
        }
        return text + "  delivered " + delivered + ", failed " + failed + ", still open " + open + "\n";
    }

    @Override
    public List<String> viewauditlog() {
        return AuditLog.getinstance().readall();
    }

    @Override
    public boolean can(String action) {
        return true;
    }

    @Override
    public User currentuser() {
        return user;
    }

    @Override
    public void watch(Observer o) {
        inventory.attach(o);
        board.attach(o);
    }

    @Override
    public void unwatch(Observer o) {
        inventory.detach(o);
        board.detach(o);
    }

    @Override
    public List<Partner> viewpartners() {
        return new ArrayList<>(store.getpartners());
    }

    @Override
    public List<Volunteer> viewvolunteers() {
        return new ArrayList<>(store.getvolunteers());
    }

    @Override
    public List<User> viewusers() {
        return new ArrayList<>(store.getusers());
    }

    @Override
    public List<AidKit> viewkits() {
        return new ArrayList<>(store.getkits());
    }

    @Override
    public List<Allocation> viewallocations() {
        return new ArrayList<>(store.getallocations());
    }

    @Override
    public List<Allocation> waitingallocations() {
        List<Allocation> list = new ArrayList<>();
        for (Allocation a : store.getallocations()) {
            if (!a.getstatus().equals("reserved")) {
                continue;
            }
            boolean busy = false;
            for (Delivery d : store.getdeliveries()) {
                if (d.getallocation() == a && !d.getstatus().equals("failed")) {
                    busy = true;
                }
            }
            if (!busy) {
                list.add(a);
            }
        }
        return list;
    }

    @Override
    public List<StockLine> viewsupplies() {
        String soon = LocalDate.now().plusDays(30).toString();
        List<StockLine> list = new ArrayList<>();
        for (String item : inventory.supplynames()) {
            int stock = inventory.getsupply(item);
            int minimum = inventory.getsupplymin(item);
            String date = inventory.getexpiry(item);
            String flag = "";
            if (stock < minimum) {
                flag = "LOW";
            }
            if (!date.equals("none") && date.compareTo(soon) <= 0) {
                flag = flag.isEmpty() ? "EXPIRES SOON" : flag + ", EXPIRES SOON";
            }
            list.add(new StockLine(item, stock, 0, stock, minimum, date, flag));
        }
        return list;
    }

    @Override
    public List<StockLine> viewkitstock() {
        List<StockLine> list = new ArrayList<>();
        for (String kit : inventory.kitnames()) {
            int available = inventory.getavailable(kit);
            String flag = available < inventory.getkitmin(kit) ? "LOW" : "";
            list.add(new StockLine(kit, inventory.getkitstock(kit), inventory.getreserved(kit), available, inventory.getkitmin(kit), "none", flag));
        }
        return list;
    }

    @Override
    public String nextcancel() {
        return dispatchmanager.nextcancel();
    }

    @Override
    public String nextretry() {
        return dispatchmanager.nextretry();
    }

    @Override
    public List<String> dispatchlog() {
        List<String> list = new ArrayList<>();
        for (String line : AuditLog.getinstance().readall()) {
            if (line.contains(",run: ") || line.contains(",cancel") || line.contains(",retry: ") || line.contains(",create delivery")) {
                list.add(line);
            }
        }
        return list;
    }

    @Override
    public List<String[]> pendingneeds() {
        List<String[]> rows = new ArrayList<>();
        for (ReliefRequest r : board.getall()) {
            String status = r.getstatus();
            if (status.equals("approved") || status.equals("under review") || status.equals("submitted")) {
                rows.add(new String[] {r.getid(), r.getpartnername(), r.requiredkit(), "" + r.getquantity(), status});
            }
            if (status.equals("partial") || status.equals("partly delivered")) {
                int given = 0;
                for (Allocation a : store.getallocations()) {
                    if (a.getrequestid().equals(r.getid())) {
                        given = given + a.getallocatedquantity();
                    }
                }
                rows.add(new String[] {r.getid(), r.getpartnername(), r.requiredkit(), "" + (r.getquantity() - given), status});
            }
        }
        return rows;
    }

    @Override
    public List<Delivery> deliveryoutcomes() {
        return new ArrayList<>(store.getdeliveries());
    }

    private void log(String action) {
        AuditLog.getinstance().log(user.getusername(), action);
    }
}
