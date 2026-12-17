package Strategy;

import Singleton.Inventory;
import java.util.ArrayList;
import java.util.List;
import model.Allocation;
import Factory.ReliefRequest;

public class FifoStrategy implements AllocationStrategy {//ely hygy el awl hya5od

    public List<Allocation> allocate(List<ReliefRequest> approved, Inventory inventory) {
        List<ReliefRequest> sorted = new ArrayList<>(approved);
        sorted.sort((a, b) -> a.getcreatedat().compareTo(b.getcreatedat()));
        List<Allocation> result = new ArrayList<>();
        for (ReliefRequest r : sorted) {
            String kit = r.requiredkit();
            int give = Math.min(inventory.getavailable(kit), r.getquantity());
            if (give > 0 && inventory.reserve(kit, give)) {
                result.add(new Allocation("", r.getid(), r.getpartnername(), kit, r.getquantity(), give, "fifo", "reserved"));
            }
        }
        return result;
    }
}
