package Factory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class ReliefRequest {
    private String id = "";
    private String partnername;
    private String type;
    private int quantity;
    private String urgency;
    private String reason;
    private String status = "submitted";
    private String createdat;
    private String rejectreason = "";
    private String reviewdecision = "";
    private String reviewnote = "";

    public ReliefRequest(String partnername, String type, int quantity, String urgency, String reason) {
        this.partnername = partnername;
        this.type = type;
        this.quantity = quantity;
        this.urgency = urgency;
        this.reason = reason;
        this.createdat = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public abstract String requiredkit();

    public void reject(String why) {
        status = "rejected";
        rejectreason = why;
    }

    public void approve() {
        status = "approved";
        rejectreason = "";
    }

    public void waitforreview() {
        status = "under review";
    }

    public void setreview(String decision, String note) {
        reviewdecision = decision;
        reviewnote = note;
    }

    public boolean isopen() {
        return status.equals("submitted") || status.equals("under review") || status.equals("approved");
    }

    public String getid() { return id; }
    public String getpartnername() { return partnername; }
    public String gettype() { return type; }
    public int getquantity() { return quantity; }
    public String geturgency() { return urgency; }
    public String getreason() { return reason; }
    public String getstatus() { return status; }
    public String getcreatedat() { return createdat; }
    public String getrejectreason() { return rejectreason; }
    public String getreviewdecision() { return reviewdecision; }
    public String getreviewnote() { return reviewnote; }

    public void setid(String id) { this.id = id; }
    public void setstatus(String status) { this.status = status; }
    public void seturgency(String urgency) { this.urgency = urgency; }
    public void setcreatedat(String createdat) { this.createdat = createdat; }
    public void setrejectreason(String rejectreason) { this.rejectreason = rejectreason; }

    public String toString() {
        String text = id + " " + getClass().getSimpleName() + " x" + quantity + " for " + partnername + " [" + urgency + "] " + status;
        if (status.equals("rejected")) {
            text = text + " - " + rejectreason;
        }
        return text;
    }
}
