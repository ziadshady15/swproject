package proxy;

import java.util.List;
import java.util.Map;
import model.AidKit;
import model.Allocation;
import model.Delivery;
import model.Donation;
import model.DonationRecord;
import model.Message;
import model.StockLine;
import model.User;
import model.Volunteer;
import observer.Observer;
import Factory.Partner;
import Factory.ReliefRequest;

public interface ReliefService {

    ReliefRequest submitrequest(String partnername, String type, int quantity, String reason);

    void reviewrequest(String requestid, boolean approve, String reason);

    List<Allocation> previewallocation(String strategy);

    List<Allocation> runallocation(String strategy);

    Delivery createdelivery(String allocationid);

    String assignvolunteer(String deliveryid, String volunteerid);

    String schedulepickup(String deliveryid, String time);

    String confirmhandoff(String deliveryid);

    String markfailed(String deliveryid, String reason);

    String canceldispatch();

    String retrydispatch();

    Donation recorddonation(String donor, String item, int quantity, String expiry);

    List<Donation> importdonations(String partnerfile);

    AidKit definekit(String name, String category, Map<String, Integer> items, String notes);

    int buildkits(String kitname, int count);

    void addpartner(String name, String contact, boolean emergency, int monthlylimit);

    void setpartneractive(String name, boolean active);

    void registervolunteer(String name, String days);

    void assignrole(String username, String role);

    List<ReliefRequest> viewrequests();

    List<Delivery> viewdeliveries();

    List<Donation> viewdonations();

    List<Message> viewnotifications();

    String inventoryreport();

    String pendingreport();

    String deliveryreport();

    List<String> viewauditlog();

    boolean can(String action);

    User currentuser();

    void watch(Observer o);

    void unwatch(Observer o);

    List<Partner> viewpartners();

    List<Volunteer> viewvolunteers();

    List<User> viewusers();

    List<AidKit> viewkits();

    List<Allocation> viewallocations();

    List<Allocation> waitingallocations();

    List<StockLine> viewsupplies();

    List<StockLine> viewkitstock();

    List<DonationRecord> previewimport(String partnerfile);

    String nextcancel();

    String nextretry();

    List<String> dispatchlog();

    List<String[]> pendingneeds();

    List<Delivery> deliveryoutcomes();
}
