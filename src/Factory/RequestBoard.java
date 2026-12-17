package Factory;

import java.util.ArrayList;
import java.util.List;
import observer.Subject;

public class RequestBoard extends Subject {
    private final List<ReliefRequest> requests = new ArrayList<>();
    private ReliefRequest lastchanged;
    private int lastnumber = 0;

    public void load(ReliefRequest request) {
        requests.add(request);
        int number = Integer.parseInt(request.getid().substring(1));
        if (number > lastnumber) {
            lastnumber = number;
        }
    }

    public void add(ReliefRequest request) {
        lastnumber++;
        request.setid("R" + lastnumber);
        requests.add(request);
    }

    public void changestatus(ReliefRequest request, String newstatus) {
        request.setstatus(newstatus);
        lastchanged = request;
        notifyobservers();
    }

    public ReliefRequest getlastchanged() {
        return lastchanged;
    }

    public ReliefRequest find(String id) {
        for (ReliefRequest r : requests) {
            if (r.getid().equals(id)) {
                return r;
            }
        }
        return null;
    }

    public List<ReliefRequest> getall() {
        return new ArrayList<>(requests);
    }

    public List<ReliefRequest> approved() {
        List<ReliefRequest> list = new ArrayList<>();
        for (ReliefRequest r : requests) {
            if (r.getstatus().equals("approved")) {
                list.add(r);
            }
        }
        return list;
    }

    public List<ReliefRequest> forpartner(String partnername) {
        List<ReliefRequest> list = new ArrayList<>();
        for (ReliefRequest r : requests) {
            if (r.getpartnername().equals(partnername)) {
                list.add(r);
            }
        }
        return list;
    }
}
