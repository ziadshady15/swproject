package observer;

import Factory.ReliefRequest;
import Factory.RequestBoard;
import storage.DataStore;

public class PartnerNotifier implements Observer {
    private final RequestBoard board;
    private final DataStore store;

    public PartnerNotifier(RequestBoard board, DataStore store) {
        this.board = board;
        this.store = store;
        board.attach(this);
    }

    public void update() {
        ReliefRequest r = board.getlastchanged();
        String text = "request " + r.getid() + " (" + r.gettype() + " x" + r.getquantity() + ") is now " + r.getstatus();
        if (r.getstatus().equals("rejected")) {
            text = text + ": " + r.getrejectreason();
        }
        store.addmessage(r.getpartnername(), "info", text);
    }
}
