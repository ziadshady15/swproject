package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import Factory.ReliefRequest;
import proxy.ReliefService;

public class ReviewScreen extends Screen {
    private final JTable table = Tables.make(new String[] {"Id", "Partner", "Type", "Kits", "Urgency", "Created"}, -1, -1);
    private final JTextArea details = new JTextArea();
    private final JButton approve = Theme.primary("Approve");
    private final JButton reject = Theme.button("Reject...");
    private List<ReliefRequest> waiting = new ArrayList<>();

    public ReviewScreen(ReliefService service, MainWindow window) {
        super(service, window, "Review", "Requests that passed the automatic checks wait here for the coordinator to review them (last link of the chain).");
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(Theme.font);
        details.setBorder(Theme.padding());
        approve.setEnabled(false);
        reject.setEnabled(false);
        reject.setForeground(Theme.red);
        approve.addActionListener(e -> decide(true));
        reject.addActionListener(e -> decide(false));
        table.getSelectionModel().addListSelectionListener(e -> showdetails());

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setOpaque(false);
        right.add(Theme.scroll(details), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(approve);
        buttons.add(reject);
        right.add(buttons, BorderLayout.SOUTH);
        JPanel detailcard = Theme.card("Details", right);
        detailcard.setPreferredSize(new Dimension(380, 10));

        JPanel center = new JPanel(new BorderLayout(Theme.pad, 0));
        center.setOpaque(false);
        center.add(Theme.card("Waiting for review", Theme.scroll(table)), BorderLayout.CENTER);
        center.add(detailcard, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
    }

    private ReliefRequest selected() {
        Object id = Tables.selected(table, 0);
        for (ReliefRequest r : waiting) {
            if (r.getid().equals(id)) {
                return r;
            }
        }
        return null;
    }

    private void showdetails() {
        ReliefRequest r = selected();
        approve.setEnabled(r != null);
        reject.setEnabled(r != null);
        if (r == null) {
            details.setText("Select a request on the left.");
            return;
        }
        details.setText("Request " + r.getid() + "\n\n"
                + "Partner:   " + r.getpartnername() + "\n"
                + "Type:      " + r.gettype() + " (" + r.getClass().getSimpleName() + ")\n"
                + "Needs:     " + r.getquantity() + " x " + r.requiredkit() + "\n"
                + "Urgency:   " + r.geturgency() + "\n"
                + "Created:   " + r.getcreatedat() + "\n\n"
                + "Reason:\n" + r.getreason() + "\n\n"
                + "Passed: required fields, eligibility.");
    }

    private void decide(boolean ok) {
        ReliefRequest r = selected();
        if (r == null) {
            return;
        }
        String id = r.getid();
        if (ok) {
            act(() -> service.reviewrequest(id, true, "approved by " + service.currentuser().getusername()), "Request " + id + " approved");
            return;
        }
        String why = ask("Reject " + id, "Reason for rejecting " + id + " (the partner will see it):");
        if (why == null) {
            return;
        }
        if (why.isEmpty()) {
            window.warning("A reason is required to reject a request");
            return;
        }
        if (!confirm("Reject request", "Reject " + id + " from " + r.getpartnername() + "?\nThis cannot be undone.")) {
            return;
        }
        act(() -> service.reviewrequest(id, false, why), "Request " + id + " rejected");
    }

    @Override
    public void refresh() {
        waiting = new ArrayList<>();
        List<Object[]> rows = new ArrayList<>();
        for (ReliefRequest r : service.viewrequests()) {
            if (r.getstatus().equals("under review")) {
                waiting.add(r);
                rows.add(new Object[] {r.getid(), r.getpartnername(), r.gettype(), r.getquantity(), r.geturgency(), r.getcreatedat()});
            }
        }
        Tables.fill(table, rows);
        showdetails();
    }
}
