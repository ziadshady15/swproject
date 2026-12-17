package Strategy;

import Singleton.Inventory;
import java.util.List;
import model.Allocation;
import Factory.ReliefRequest;

public interface AllocationStrategy {
    List<Allocation> allocate(List<ReliefRequest> approved, Inventory inventory);
}
