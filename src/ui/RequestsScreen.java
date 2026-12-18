package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import model.User;
import Factory.Partner;
import Factory.ReliefRequest;
import proxy.ReliefService;

public class RequestsScreen extends Screen {
    private final JComboBox<String> partner = new JComboBox<>();
    private final JComboBox<String> type = new JComboBox<>(new String[] {"food", "hygiene", "shelter"});
    private final JTextField quantity = new JTextField(6);
    private final JTextField reason = new JTextField(20);
    private final JLabel result = new JLabel(" ");
    private final JTable table = Tables.make(new String[] {"Id", "Partner", "Type", "Kits", "Urgency", "Status", "Created", "Reject reason"}, 5, -1);
    private final boolean ispartner;
    private JLabel quantityerror;
    private JLabel reasonerror;

    public RequestsScreen(ReliefService service, MainWindow window) {
        super(service, window, service.currentuser().getrole().equals("partner") ? "My requests" : "Requests",
                "Submit a request (Factory Method). It passes the checks one by one (Chain of Responsibility).");
        User user = service.currentuser();
        ispartner = user.getrole().equals("partner");
        Form form = new Form();
        JComponent who;
        if (ispartner) {
            JLabel fixed = new JLabel(user.getlink());
            fixed.setFont(Theme.bold);
            who = fixed;
        } else {
            who = partner;
        }
        form.addfield("Partner", who);
        form.addfield("Type", type);
        quantityerror = form.addfield("Quantity (kits)", quantity);
        reasonerror = form.addfield("Reason", reason);
        JButton submit = Theme.primary("Submit request");
        submit.addActionListener(e -> submit());
        form.addbuttons(submit);
        result.setFont(Theme.bold);
        form.addwide(result);
        form.addwide(Theme.note("<html>Checks: required fields, then eligibility (active partner, no open request of the same type, monthly limit), then the coordinator reviews it.</html>"));
        form.addfiller();
        JPanel formcard = Theme.card("New request", form);
        formcard.setPreferredSize(new Dimension(360, 10));

        Tables.widths(table, 45, 150, 60, 45, 65, 140, 135, 260);
        if (ispartner) {
            table.removeColumn(table.getColumnModel().getColumn(1));
        }
        JPanel center = new JPanel(new BorderLayout(Theme.pad, 0));
        center.setOpaque(false);
        center.add(formcard, BorderLayout.WEST);
        center.add(Theme.card(ispartner ? "My requests" : "All requests", Theme.scroll(table)), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void submit() {
        int count = number(quantity.getText());
        boolean ok = check(count > 0, quantityerror, "Quantity must be more than 0");
        ok = check(!reason.getText().isBlank(), reasonerror, "Reason is required") && ok;
        if (!ok) {
            return;
        }
        String who = ispartner ? service.currentuser().getlink() : String.valueOf(partner.getSelectedItem());
        String kind = type.getSelectedItem().toString();
        String why = reason.getText().trim();
        ReliefRequest[] made = new ReliefRequest[1];
        if (safe(() -> made[0] = service.submitrequest(who, kind, count, why))) {
            ReliefRequest r = made[0];
            if (r.getstatus().equals("rejected")) {
                result.setForeground(Theme.red);
                result.setText("<html>" + r.getid() + " rejected: " + r.getrejectreason() + "</html>");
                window.warning(r.getid() + " was rejected: " + r.getrejectreason());
            } else {
                result.setForeground(Theme.green);
                result.setText(r.getid() + " " + r.getClass().getSimpleName() + " is " + r.getstatus());
                window.success("Request " + r.getid() + " submitted, now " + r.getstatus());
                quantity.setText("");
                reason.setText("");
            }
            safe(this::refresh);
        }
    }

    @Override
    public void refresh() {
        if (!ispartner && service.can("managepartners")) {
            Object chosen = partner.getSelectedItem();
            partner.removeAllItems();
            for (Partner p : service.viewpartners()) {
                partner.addItem(p.getname());
            }
            if (chosen != null) {
                partner.setSelectedItem(chosen);
            }
        }
        List<Object[]> rows = new ArrayList<>();
        List<ReliefRequest> list = service.viewrequests();
        for (int i = list.size() - 1; i >= 0; i--) {
            ReliefRequest r = list.get(i);
            rows.add(new Object[] {r.getid(), r.getpartnername(), r.gettype(), r.getquantity(), r.geturgency(), r.getstatus(), r.getcreatedat(), r.getrejectreason()});
        }
        Tables.fill(table, rows);
    }
}
