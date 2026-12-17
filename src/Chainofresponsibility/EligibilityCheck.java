package Chainofresponsibility;

import java.util.List;
import Factory.Partner;
import Factory.ReliefRequest;
import Factory.RequestBoard;

public class EligibilityCheck extends RequestCheck {
    private final RequestBoard board;
    private final List<Partner> partners;

    public EligibilityCheck(RequestBoard board, List<Partner> partners) {
        this.board = board;
        this.partners = partners;
    }

    public void handle(ReliefRequest r) {
        Partner partner = null;
        for (Partner p : partners) {
            if (p.getname().equals(r.getpartnername())) {
                partner = p;
            }
        }
        if (partner == null) {
            r.reject("unknown partner");
            return;
        }
        if (!partner.isactive()) {
            r.reject("partner is not active");
            return;
        }
        String month = r.getcreatedat().substring(0, 7);
        int used = 0;
        for (ReliefRequest other : board.getall()) {
            if (other == r || !other.getpartnername().equals(r.getpartnername())) {
                continue;
            }
            if (other.gettype().equals(r.gettype()) && other.isopen()) {
                r.reject("an open " + r.gettype() + " request already exists (" + other.getid() + ")");
                return;
            }
            if (!other.getstatus().equals("rejected") && other.getcreatedat().startsWith(month)) {
                used = used + other.getquantity();
            }
        }
        if (used + r.getquantity() > partner.getmonthlylimit()) {
            r.reject("monthly limit is " + partner.getmonthlylimit() + " kits and " + used + " are already requested");
            return;
        }
        forward(r);
    }
}
