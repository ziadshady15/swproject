package Strategy;

import Singleton.Inventory;
import java.util.ArrayList;
import java.util.List;
import model.Allocation;
import Factory.ReliefRequest;

public class UrgencyFirstStrategy implements AllocationStrategy {//coordinator byhot el urgency level we lw haga high high ely geh el awl hwa ely yd5ol

    public List<Allocation> allocate(List<ReliefRequest> approved, Inventory inventory) {
        List<ReliefRequest> sorted = new ArrayList<>(approved);
        sorted.sort((a, b) -> {
            if (rank(a) != rank(b)) {
                return rank(a) - rank(b);
            }
            return a.getcreatedat().compareTo(b.getcreatedat());
        });
        List<Allocation> result = new ArrayList<>();
        for (ReliefRequest r : sorted) {
            String kit = r.requiredkit();
            int give = Math.min(inventory.getavailable(kit), r.getquantity());
            if (give > 0 && inventory.reserve(kit, give)) {
                result.add(new Allocation("", r.getid(), r.getpartnername(), kit, r.getquantity(), give, "urgency", "reserved"));
            }
        }
        return result;
    }

    private int rank(ReliefRequest r) {
        if (r.geturgency().equals("high")) {
            return 0;
        }
        if (r.geturgency().equals("medium")) {
            return 1;
        }
        return 2;
    }
}
