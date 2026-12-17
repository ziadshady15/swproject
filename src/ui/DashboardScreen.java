package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import model.Delivery;
import model.Message;
import model.StockLine;
import Factory.ReliefRequest;
import proxy.ReliefService;

public class DashboardScreen extends Screen {
    private final JLabel openrequests = new JLabel("-");
    private final JLabel kitsavailable = new JLabel("-");
    private final JLabel inprogress = new JLabel("-");
    private final JLabel alerts = new JLabel("-");
    private final JTable stock = Tables.make(new String[] {"Supply", "Stock", "Minimum", "Expires", "Flag"}, -1, 4);
    private final JTable latest = Tables.make(new String[] {"Level", "Message", "Time"}, 0, -1);

    public DashboardScreen(ReliefService service, MainWindow window) {
        super(service, window, "Dashboard", "Live overview. Updates itself when stock or requests change (Observer).");
        JPanel numbers = new JPanel(new GridLayout(1, 4, Theme.pad, 0));
        numbers.setOpaque(false);
        numbers.add(number("Open requests", openrequests));
        numbers.add(number("Kits available", kitsavailable));
        numbers.add(number("Deliveries in progress", inprogress));
        numbers.add(number("Active alerts", alerts));

        JPanel tables = new JPanel(new GridLayout(1, 2, Theme.pad, 0));
        tables.setOpaque(false);
        if (service.can("viewreports")) {
            tables.add(Theme.card("Low stock or expiring soon", Theme.scroll(stock)));
        }
        Tables.widths(latest, 80, 420, 140);
        tables.add(Theme.card("Latest notifications", Theme.scroll(latest)));

        JPanel center = new JPanel(new BorderLayout(0, Theme.pad));
        center.setOpaque(false);
        center.add(numbers, BorderLayout.NORTH);
        center.add(tables, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel number(String caption, JLabel value) {
        value.setFont(Theme.big);
        value.setForeground(Theme.accent);
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Theme.panel);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, Theme.accent),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.line), Theme.padding())));
        p.add(value, BorderLayout.CENTER);
        p.add(Theme.note(caption), BorderLayout.SOUTH);
        return p;
    }

    @Override
    public void refresh() {
        if (service.can("viewrequests")) {
            int open = 0;
            for (ReliefRequest r : service.viewrequests()) {
                if (r.isopen()) {
                    open++;
                }
            }
            openrequests.setText("" + open);
        }
        if (service.can("viewreports")) {
            int total = 0;
            for (StockLine k : service.viewkitstock()) {
                total = total + k.getavailable();
            }
            kitsavailable.setText("" + total);
            List<Object[]> rows = new ArrayList<>();
            for (StockLine s : service.viewsupplies()) {
                if (!s.getflag().isEmpty()) {
                    rows.add(new Object[] {s.getname(), s.getstock(), s.getminimum(), s.getexpiry(), s.getflag()});
                }
            }
            Tables.fill(stock, rows);
        }
        List<Delivery> deliveries = null;
        if (service.can("viewdeliveries")) {
            deliveries = service.viewdeliveries();
        } else if (service.can("viewreports")) {
            deliveries = service.deliveryoutcomes();
        }
        if (deliveries != null) {
            int count = 0;
            for (Delivery d : deliveries) {
                if (!d.getstatus().equals("delivered") && !d.getstatus().equals("failed")) {
                    count++;
                }
            }
            inprogress.setText("" + count);
        }
        List<Message> messages = service.viewnotifications();
        int active = 0;
        for (Message m : messages) {
            if (!m.getlevel().equals("info")) {
                active++;
            }
        }
        alerts.setText("" + active);
        alerts.setForeground(active > 0 ? Theme.red : Theme.accent);
        List<Object[]> rows = new ArrayList<>();
        for (int i = messages.size() - 1; i >= 0 && rows.size() < 8; i--) {
            Message m = messages.get(i);
            rows.add(new Object[] {m.getlevel(), m.gettext(), m.gettime()});
        }
        Tables.fill(latest, rows);
    }
}
