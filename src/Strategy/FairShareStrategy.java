package Strategy;

import Singleton.Inventory;
import java.util.ArrayList;
import java.util.List;
import model.Allocation;
import Factory.ReliefRequest;

public class FairShareStrategy implements AllocationStrategy {//lw el haga msh htkfy httwz3 bel tsawy

    public List<Allocation> allocate(List<ReliefRequest> approved, Inventory inventory) {
        List<ReliefRequest> sorted = new ArrayList<>(approved);
        sorted.sort((a, b) -> a.getcreatedat().compareTo(b.getcreatedat()));
        List<String> kitnames = new ArrayList<>();
        for (ReliefRequest r : sorted) {
            if (!kitnames.contains(r.requiredkit())) {
                kitnames.add(r.requiredkit());
            }
        }
        List<Allocation> result = new ArrayList<>();
        for (String kit : kitnames) {
            List<ReliefRequest> group = new ArrayList<>();
            int total = 0;
            for (ReliefRequest r : sorted) {
                if (r.requiredkit().equals(kit)) {
                    group.add(r);
                    total = total + r.getquantity();
                }
            }
            int available = inventory.getavailable(kit);
            int[] shares = new int[group.size()];
            int given = 0;
            for (int i = 0; i < group.size(); i++) {
                int asked = group.get(i).getquantity();
                if (total <= available) {
                    shares[i] = asked;
                } else {
                    shares[i] = asked * available / total;
                }
                given = given + shares[i];
            }
            int left = Math.min(available, total) - given;
            for (int i = 0; i < group.size() && left > 0; i++) {
                if (shares[i] < group.get(i).getquantity()) {
                    shares[i]++;
                    left--;
                }
            }
            for (int i = 0; i < group.size(); i++) {
                ReliefRequest r = group.get(i);
                if (shares[i] > 0 && inventory.reserve(kit, shares[i])) {
                    result.add(new Allocation("", r.getid(), r.getpartnername(), kit, r.getquantity(), shares[i], "fairshare", "reserved"));
                }
            }
        }
        return result;
    }
}
