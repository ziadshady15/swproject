package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import model.Allocation;
import model.Delivery;
import model.Volunteer;
import proxy.ReliefService;

public class DispatchScreen extends Screen {
    private final boolean candispatch;
    private final JTable waiting = Tables.make(new String[] {"Allocation", "Request", "Partner", "Kit", "Kits"});
    private final JTable deliveries = Tables.make(new String[] {"Delivery", "Partner", "Kits", "Kit", "Volunteer", "Pickup", "Status", "Note"}, 6, -1);
    private final JTable log = Tables.make(new String[] {"Time", "User", "Action"});
    private final JComboBox<String> volunteer = new JComboBox<>();
    private final JSpinner day = new JSpinner(new SpinnerDateModel());
    private final JSpinner time = new JSpinner(new SpinnerDateModel());
    private final JLabel cancellabel = Theme.note("Nothing to cancel");
    private final JLabel retrylabel = Theme.note("Nothing to retry");
    private final JButton cancel = Theme.button("Cancel last");
    private final JButton retry = Theme.button("Retry");

    public DispatchScreen(ReliefService service, MainWindow window) {
        super(service, window, service.can("dispatch") ? "Dispatch" : "My deliveries",
                service.can("dispatch") ? "Each button runs a command. Cancel undoes the last one and Retry redoes it (Command). Every step is audited."
                        : "Your deliveries. Confirm the handoff when the kits are delivered.");
        candispatch = service.can("dispatch");
        Tables.widths(deliveries, 70, 200, 50, 100, 80, 130, 120, 160);
        day.setEditor(new JSpinner.DateEditor(day, "yyyy-MM-dd"));
        time.setEditor(new JSpinner.DateEditor(time, "HH:mm"));
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        tomorrow.set(Calendar.HOUR_OF_DAY, 10);
        tomorrow.set(Calendar.MINUTE, 0);
        day.setValue(tomorrow.getTime());
        time.setValue(tomorrow.getTime());

        JButton confirm = Theme.primary("Confirm handoff");
        confirm.addActionListener(e -> confirmhandoff());

        JPanel center = new JPanel(new BorderLayout(0, Theme.pad));
        center.setOpaque(false);
        if (!candispatch) {
            JPanel p = new JPanel(new BorderLayout(0, 8));
            p.setOpaque(false);
            p.add(Theme.scroll(deliveries), BorderLayout.CENTER);
            JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            b.setOpaque(false);
            b.add(confirm);
            p.add(b, BorderLayout.SOUTH);
            center.add(Theme.card("My deliveries", p), BorderLayout.CENTER);
            add(center, BorderLayout.CENTER);
            return;
        }

        JButton create = Theme.primary("Create delivery");
        create.addActionListener(e -> createdelivery());
        JPanel waitpanel = new JPanel(new BorderLayout(0, 8));
        waitpanel.setOpaque(false);
        waitpanel.add(Theme.scroll(waiting), BorderLayout.CENTER);
        JPanel wb = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wb.setOpaque(false);
        wb.add(create);
        waitpanel.add(wb, BorderLayout.SOUTH);
        JPanel waitcard = Theme.card("Allocations waiting for delivery", waitpanel);
        waitcard.setPreferredSize(new Dimension(430, 10));

        Form actions = new Form();
        JButton assign = Theme.button("Assign volunteer");
        assign.addActionListener(e -> assign());
        JPanel assignrow = new JPanel(new BorderLayout(8, 0));
        assignrow.setOpaque(false);
        assignrow.add(volunteer, BorderLayout.CENTER);
        assignrow.add(assign, BorderLayout.EAST);
        actions.addplain("Free volunteer", assignrow);
        JButton schedule = Theme.button("Schedule pickup");
        schedule.addActionListener(e -> schedule());
        JPanel schedulerow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        schedulerow.setOpaque(false);
        schedulerow.add(day);
        schedulerow.add(time);
        schedulerow.add(schedule);
        actions.addplain("Pickup", schedulerow);
        JButton failed = Theme.button("Mark failed...");
        failed.setForeground(Theme.red);
        failed.addActionListener(e -> markfailed());
        actions.addbuttons(confirm, failed);
        cancel.addActionListener(e -> act(() -> report(service.canceldispatch()), null));
        retry.addActionListener(e -> act(() -> report(service.retrydispatch()), null));
        JPanel undo = new JPanel(new GridLayout(2, 1, 0, 6));
        undo.setOpaque(false);
        JPanel c1 = new JPanel(new BorderLayout(8, 0));
        c1.setOpaque(false);
        c1.add(cancel, BorderLayout.WEST);
        c1.add(cancellabel, BorderLayout.CENTER);
        JPanel c2 = new JPanel(new BorderLayout(8, 0));
        c2.setOpaque(false);
        c2.add(retry, BorderLayout.WEST);
        c2.add(retrylabel, BorderLayout.CENTER);
        undo.add(c1);
        undo.add(c2);
        actions.addwide(undo);
        actions.addfiller();
        JPanel actioncard = Theme.card("Selected delivery", actions);

        JPanel top = new JPanel(new BorderLayout(Theme.pad, 0));
        top.setOpaque(false);
        top.add(waitcard, BorderLayout.WEST);
        top.add(actioncard, BorderLayout.CENTER);
        top.setPreferredSize(new Dimension(10, 240));

        Tables.widths(log, 140, 70, 500);
        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, Theme.pad));
        bottom.setOpaque(false);
        bottom.add(Theme.card("Deliveries", Theme.scroll(deliveries)));
        bottom.add(Theme.card("Dispatch audit log", Theme.scroll(log)));

        center.add(top, BorderLayout.NORTH);
        center.add(bottom, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void report(String message) {
        if (message.startsWith("done") || message.startsWith("cancelled") || message.startsWith("retried")) {
            window.success(message);
        } else {
            window.warning(message);
        }
    }

    private String selecteddelivery() {
        Object id = Tables.selected(deliveries, 0);
        if (id == null) {
            window.warning("Select a delivery in the Deliveries table first");
            return null;
        }
        return id.toString();
    }

    private void createdelivery() {
        Object id = Tables.selected(waiting, 0);
        if (id == null) {
            window.warning("Select an allocation first");
            return;
        }
        Delivery[] made = new Delivery[1];
        if (safe(() -> made[0] = service.createdelivery(id.toString()))) {
            window.success("Created delivery " + made[0].getid() + " for " + id);
            safe(this::refresh);
        }
    }

    private void assign() {
        String id = selecteddelivery();
        Object v = volunteer.getSelectedItem();
        if (id == null) {
            return;
        }
        if (v == null) {
            window.warning("No free volunteer");
            return;
        }
        String vid = v.toString().split(" ")[0];
        act(() -> report(service.assignvolunteer(id, vid)), null);
    }

    private void schedule() {
        String id = selecteddelivery();
        if (id == null) {
            return;
        }
        String when = new SimpleDateFormat("yyyy-MM-dd").format((Date) day.getValue()) + " " + new SimpleDateFormat("HH:mm").format((Date) time.getValue());
        act(() -> report(service.schedulepickup(id, when)), null);
    }

    private void confirmhandoff() {
        String id = selecteddelivery();
        if (id == null) {
            return;
        }
        if (!confirm("Confirm handoff", "Confirm that " + id + " was handed over?\nThe kits leave the stock and this cannot be cancelled.")) {
            return;
        }
        act(() -> report(service.confirmhandoff(id)), null);
    }

    private void markfailed() {
        String id = selecteddelivery();
        if (id == null) {
            return;
        }
        String why = ask("Mark " + id + " failed", "What went wrong?");
        if (why == null) {
            return;
        }
        if (why.isEmpty()) {
            window.warning("A reason is required to mark a delivery failed");
            return;
        }
        act(() -> report(service.markfailed(id, why)), null);
    }

    @Override
    public void refresh() {
        Object chosen = Tables.selected(deliveries, 0);
        List<Object[]> rows = new ArrayList<>();
        for (Delivery d : service.viewdeliveries()) {
            Allocation a = d.getallocation();
            rows.add(new Object[] {d.getid(), a.getpartnername(), a.getallocatedquantity(), a.getkitname(), d.getvolunteer(), d.getpickuptime(), d.getstatus(), d.getnote()});
        }
        Tables.fill(deliveries, rows);
        reselect(chosen);
        if (!candispatch) {
            return;
        }
        rows = new ArrayList<>();
        for (Allocation a : service.waitingallocations()) {
            rows.add(new Object[] {a.getid(), a.getrequestid(), a.getpartnername(), a.getkitname(), a.getallocatedquantity()});
        }
        Tables.fill(waiting, rows);
        volunteer.removeAllItems();
        for (Volunteer v : service.viewvolunteers()) {
            if (!v.isbusy()) {
                volunteer.addItem(v.getid() + " " + v.getname() + " (" + v.getdays().replace(";", ", ") + ")");
            }
        }
        String undo = service.nextcancel();
        String redo = service.nextretry();
        cancel.setEnabled(!undo.isEmpty());
        retry.setEnabled(!redo.isEmpty());
        cancellabel.setText(undo.isEmpty() ? "Nothing to cancel" : "will undo: " + undo);
        retrylabel.setText(redo.isEmpty() ? "Nothing to retry" : "will redo: " + redo);
        rows = new ArrayList<>();
        List<String> lines = service.dispatchlog();
        for (int i = lines.size() - 1; i >= 0; i--) {
            String[] p = lines.get(i).split(",", 3);
            rows.add(new Object[] {p[0], p[1], p.length > 2 ? p[2] : ""});
        }
        Tables.fill(log, rows);
    }

    private void reselect(Object id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < deliveries.getRowCount(); i++) {
            if (id.equals(deliveries.getValueAt(i, 0))) {
                deliveries.setRowSelectionInterval(i, i);
            }
        }
    }
}
