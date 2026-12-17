package Strategy;

import Singleton.Inventory;
import java.util.List;
import model.Allocation;
import Factory.ReliefRequest;
import Factory.RequestBoard;

public class AllocationManager {
    private AllocationStrategy strategy;
    private final Inventory inventory;
    private final RequestBoard board;

    public AllocationManager(Inventory inventory, RequestBoard board) {
        this.inventory = inventory;
        this.board = board;
    }

    public void setstrategy(AllocationStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Allocation> preview() {
        inventory.startpreview();
        List<Allocation> result = strategy.allocate(board.approved(), inventory);
        inventory.endpreview();
        return result;
    }

    public List<Allocation> runallocation() {
        List<Allocation> result = strategy.allocate(board.approved(), inventory);
        for (Allocation a : result) {
            ReliefRequest r = board.find(a.getrequestid());
            board.changestatus(r, a.isfull() ? "allocated" : "partial");
        }
        return result;
    }
}
