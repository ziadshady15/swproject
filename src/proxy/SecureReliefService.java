package proxy;

import Singleton.AuditLog;
import java.util.List;
import java.util.Map;
import model.AidKit;
import model.Allocation;
import model.Delivery;
import model.Donation;
import model.DonationRecord;
import model.Message;
import model.StockLine;
import model.Volunteer;
import observer.Observer;
import Factory.Partner;
import model.User;
import Factory.ReliefRequest;

public class SecureReliefService implements ReliefService {

    private RealReliefService real;
    private User user;

    public SecureReliefService(RealReliefService real, User user) {
        this.real = real;
        this.user = user;
    }

    public User getuser() {
        return user;
    }

    private boolean allowed(String action) {
        String role = user.getrole();
        if (role.equals("coordinator")) {
            return true;
        }
        String list = "";
        if (role.equals("reviewer")) {
            list = "reviewrequest,viewrequests,viewreports,viewnotifications";
        } else if (role.equals("warehouse")) {
            list = "recorddonation,importdonations,buildkits,viewrequests,viewdonations,viewreports,viewnotifications";
        } else if (role.equals("dispatcher")) {
            list = "dispatch,viewrequests,viewdeliveries,viewvolunteers,viewallocations,viewreports,viewnotifications";
        } else if (role.equals("volunteer")) {
            list = "confirmhandoff,viewdeliveries,viewnotifications";
        } else if (role.equals("partner")) {
            list = "submitrequest,viewrequests,viewnotifications";
        } else if (role.equals("donor")) {
            list = "recorddonation,viewdonations,viewnotifications";
        }
        for (String a : list.split(",")) {
            if (a.equals(action)) {
                return true;
            }
        }
        return false;
    }

    private void check(String action) {
        if (!allowed(action)) {
            deny(action);
        }
    }

    private void deny(String action) {
        AuditLog.getinstance().log(user.getusername(), "denied: " + action);
        throw new SecurityException("not allowed: " + action + " (user " + user.getusername() + ", role " + user.getrole() + ")");
    }

    @Override
    public ReliefRequest submitrequest(String partnername, String type, int quantity, String reason) {
        check("submitrequest");
        if (user.getrole().equals("partner") && !partnername.equals(user.getlink())) {
            deny("submitrequest for another partner");
        }
        return real.submitrequest(partnername, type, quantity, reason);
    }

    @Override
    public void reviewrequest(String requestid, boolean approve, String reason) {
        check("reviewrequest");
        real.reviewrequest(requestid, approve, reason);
    }

    @Override
    public List<Allocation> previewallocation(String strategy) {
        check("runallocation");
        return real.previewallocation(strategy);
    }

    @Override
    public List<Allocation> runallocation(String strategy) {
        check("runallocation");
        return real.runallocation(strategy);
    }

    @Override
    public Delivery createdelivery(String allocationid) {
        check("Command");
        return real.createdelivery(allocationid);
    }

    @Override
    public String assignvolunteer(String deliveryid, String volunteerid) {
        check("Command");
        return real.assignvolunteer(deliveryid, volunteerid);
    }

    @Override
    public String schedulepickup(String deliveryid, String time) {
        check("Command");
        return real.schedulepickup(deliveryid, time);
    }

    @Override
    public String confirmhandoff(String deliveryid) {
        if (user.getrole().equals("volunteer")) {
            check("confirmhandoff");
            Delivery d = real.finddelivery(deliveryid);
            if (d == null || !d.getvolunteer().equals(user.getlink())) {
                deny("confirmhandoff of a delivery that is not yours");
            }
        } else {
            check("Command");
        }
        return real.confirmhandoff(deliveryid);
    }

    @Override
    public String markfailed(String deliveryid, String reason) {
        check("Command");
        return real.markfailed(deliveryid, reason);
    }

    @Override
    public String canceldispatch() {
        check("Command");
        return real.canceldispatch();
    }

    @Override
    public String retrydispatch() {
        check("Command");
        return real.retrydispatch();
    }

    @Override
    public Donation recorddonation(String donor, String item, int quantity, String expiry) {
        check("recorddonation");
        if (user.getrole().equals("donor") && !donor.equals(user.getlink())) {
            deny("recorddonation for another donor");
        }
        return real.recorddonation(donor, item, quantity, expiry);
    }

    @Override
    public List<Donation> importdonations(String partnerfile) {
        check("importdonations");
        return real.importdonations(partnerfile);
    }

    @Override
    public AidKit definekit(String name, String category, Map<String, Integer> items, String notes) {
        check("buildkits");
        return real.definekit(name, category, items, notes);
    }

    @Override
    public int buildkits(String kitname, int count) {
        check("buildkits");
        return real.buildkits(kitname, count);
    }

    @Override
    public void addpartner(String name, String contact, boolean emergency, int monthlylimit) {
        check("managepartners");
        real.addpartner(name, contact, emergency, monthlylimit);
    }

    @Override
    public void setpartneractive(String name, boolean active) {
        check("managepartners");
        real.setpartneractive(name, active);
    }

    @Override
    public void registervolunteer(String name, String days) {
        check("managepartners");
        real.registervolunteer(name, days);
    }

    @Override
    public void assignrole(String username, String role) {
        check("managepartners");
        real.assignrole(username, role);
    }

    @Override
    public List<ReliefRequest> viewrequests() {
        check("viewrequests");
        return real.viewrequests();
    }

    @Override
    public List<Delivery> viewdeliveries() {
        check("viewdeliveries");
        return real.viewdeliveries();
    }

    @Override
    public List<Donation> viewdonations() {
        check("viewdonations");
        return real.viewdonations();
    }

    @Override
    public List<Message> viewnotifications() {
        check("viewnotifications");
        return real.viewnotifications();
    }

    @Override
    public String inventoryreport() {
        check("viewreports");
        return real.inventoryreport();
    }

    @Override
    public String pendingreport() {
        check("viewreports");
        return real.pendingreport();
    }

    @Override
    public String deliveryreport() {
        check("viewreports");
        return real.deliveryreport();
    }

    @Override
    public List<String> viewauditlog() {
        check("viewauditlog");
        return real.viewauditlog();
    }

    @Override
    public boolean can(String action) {
        return allowed(action);
    }

    @Override
    public User currentuser() {
        return user;
    }

    @Override
    public void watch(Observer o) {
        real.watch(o);
    }

    @Override
    public void unwatch(Observer o) {
        real.unwatch(o);
    }

    @Override
    public List<Partner> viewpartners() {
        check("managepartners");
        return real.viewpartners();
    }

    @Override
    public List<Volunteer> viewvolunteers() {
        check("viewvolunteers");
        return real.viewvolunteers();
    }

    @Override
    public List<User> viewusers() {
        check("managepartners");
        return real.viewusers();
    }

    @Override
    public List<AidKit> viewkits() {
        check("buildkits");
        return real.viewkits();
    }

    @Override
    public List<Allocation> viewallocations() {
        check("viewallocations");
        return real.viewallocations();
    }

    @Override
    public List<Allocation> waitingallocations() {
        check("Command");
        return real.waitingallocations();
    }

    @Override
    public List<StockLine> viewsupplies() {
        check("viewreports");
        return real.viewsupplies();
    }

    @Override
    public List<StockLine> viewkitstock() {
        check("viewreports");
        return real.viewkitstock();
    }

    @Override
    public List<DonationRecord> previewimport(String partnerfile) {
        check("importdonations");
        return real.previewimport(partnerfile);
    }

    @Override
    public String nextcancel() {
        check("Command");
        return real.nextcancel();
    }

    @Override
    public String nextretry() {
        check("Command");
        return real.nextretry();
    }

    @Override
    public List<String> dispatchlog() {
        check("Command");
        return real.dispatchlog();
    }

    @Override
    public List<String[]> pendingneeds() {
        check("viewreports");
        return real.pendingneeds();
    }

    @Override
    public List<Delivery> deliveryoutcomes() {
        check("viewreports");
        return real.deliveryoutcomes();
    }
}
