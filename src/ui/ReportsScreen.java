package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import model.Allocation;
import model.Delivery;
import model.StockLine;
import proxy.ReliefService;

public class ReportsScreen extends Screen {
    private final JTable supplies = Tables.make(new String[] {"Supply", "Stock", "Minimum", "Expires", "Flag"}, -1, 4);
    private final JTable kits = Tables.make(new String[] {"Kit", "Stock", "Reserved", "Available", "Minimum", "Flag"}, -1, 5);
    private final JTable pending = Tables.make(new String[] {"Request", "Partner", "Kit", "Kits still needed", "Status"}, 4, -1);
    private final JTable outcomes = Tables.make(new String[] {"Delivery", "Partner", "Kits", "Kit", "Volunteer", "Pickup", "Status", "Note"}, 6, -1);
    private final JTable audit = Tables.make(new String[] {"Time", "User", "Action"});
    private final JLabel delivered = new JLabel("0");
    private final JLabel failed = new JLabel("0");
    private final JLabel open = new JLabel("0");

    public ReportsScreen(ReliefService service, MainWindow window) {
        super(service, window, "Reports", "Inventory, pending needs and delivery outcomes. Refreshes by Observer.");
        JTabbedPane tabs = new JTabbedPane();

        JPanel inventory = new JPanel(new GridLayout(2, 1, 0, Theme.pad));
        inventory.setBackground(Theme.background);
        inventory.setBorder(Theme.padding());
        inventory.add(Theme.card("Supplies (red = low, amber = expires within 30 days)", Theme.scroll(supplies)));
        inventory.add(Theme.card("Kits", Theme.scroll(kits)));
        tabs.addTab("Inventory", inventory);

        JPanel needs = new JPanel(new BorderLayout());
        needs.setBackground(Theme.background);
        needs.setBorder(Theme.padding());
        needs.add(Theme.card("Approved, waiting or only partly filled requests", Theme.scroll(pending)), BorderLayout.CENTER);
        tabs.addTab("Pending needs", needs);

        JPanel numbers = new JPanel(new GridLayout(1, 3, Theme.pad, 0));
        numbers.setOpaque(false);
        numbers.add(number("Delivered", delivered, Theme.darkgreen));
        numbers.add(number("Failed", failed, Theme.red));
        numbers.add(number("Still open", open, Theme.blue));
        JPanel delivery = new JPanel(new BorderLayout(0, Theme.pad));
        delivery.setBackground(Theme.background);
        delivery.setBorder(Theme.padding());
        delivery.add(numbers, BorderLayout.NORTH);
        delivery.add(Theme.card("All deliveries", Theme.scroll(outcomes)), BorderLayout.CENTER);
        tabs.addTab("Delivery outcomes", delivery);

        if (service.can("viewauditlog")) {
            Tables.widths(audit, 150, 90, 700);
            JPanel log = new JPanel(new BorderLayout());
            log.setBackground(Theme.background);
            log.setBorder(Theme.padding());
            log.add(Theme.card("Every action and every denied attempt (newest first)", Theme.scroll(audit)), BorderLayout.CENTER);
            tabs.addTab("Audit log", log);
        }
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel number(String caption, JLabel value, Color color) {
        value.setFont(Theme.big);
        value.setForeground(color);
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Theme.panel);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.line), Theme.padding())));
        p.add(value, BorderLayout.CENTER);
        p.add(Theme.note(caption), BorderLayout.SOUTH);
        return p;
    }

    @Override
    public void refresh() {
        List<Object[]> rows = new ArrayList<>();
        for (StockLine s : service.viewsupplies()) {
            rows.add(new Object[] {s.getname(), s.getstock(), s.getminimum(), s.getexpiry(), s.getflag()});
        }
        Tables.fill(supplies, rows);
        rows = new ArrayList<>();
        for (StockLine k : service.viewkitstock()) {
            rows.add(new Object[] {k.getname(), k.getstock(), k.getreserved(), k.getavailable(), k.getminimum(), k.getflag()});
        }
        Tables.fill(kits, rows);
        rows = new ArrayList<>();
        for (String[] p : service.pendingneeds()) {
            rows.add(new Object[] {p[0], p[1], p[2], Integer.parseInt(p[3]), p[4]});
        }
        Tables.fill(pending, rows);
        rows = new ArrayList<>();
        int done = 0;
        int bad = 0;
        int still = 0;
        for (Delivery d : service.deliveryoutcomes()) {
            Allocation a = d.getallocation();
            rows.add(new Object[] {d.getid(), a.getpartnername(), a.getallocatedquantity(), a.getkitname(), d.getvolunteer(), d.getpickuptime(), d.getstatus(), d.getnote()});
            if (d.getstatus().equals("delivered")) {
                done++;
            } else if (d.getstatus().equals("failed")) {
                bad++;
            } else {
                still++;
            }
        }
        Tables.fill(outcomes, rows);
        delivered.setText("" + done);
        failed.setText("" + bad);
        open.setText("" + still);
        if (service.can("viewauditlog")) {
            rows = new ArrayList<>();
            List<String> lines = service.viewauditlog();
            for (int i = lines.size() - 1; i >= 0; i--) {
                String[] p = lines.get(i).split(",", 3);
                rows.add(new Object[] {p[0], p[1], p.length > 2 ? p[2] : ""});
            }
            Tables.fill(audit, rows);
        }
    }
}
