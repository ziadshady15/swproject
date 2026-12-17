package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import model.User;
import model.Volunteer;
import Factory.Partner;
import proxy.ReliefService;

public class PartnersScreen extends Screen {
    private final JTable partners = Tables.make(new String[] {"Name", "Kind", "Contact", "Monthly limit", "Status"}, 4, -1);
    private final JTable volunteers = Tables.make(new String[] {"Id", "Name", "Available days", "Status"}, 3, -1);
    private final JTable users = Tables.make(new String[] {"Username", "Name", "Role", "Linked to"});
    private final JTextField partnername = new JTextField(18);
    private final JTextField contact = new JTextField(18);
    private final JCheckBox emergency = new JCheckBox("Emergency partner (requests get high urgency)");
    private final JTextField limit = new JTextField("40", 6);
    private final JTextField volunteername = new JTextField(18);
    private final JCheckBox[] days = new JCheckBox[7];
    private final JComboBox<String> usercombo = new JComboBox<>();
    private final JComboBox<String> rolecombo = new JComboBox<>(new String[] {"coordinator", "reviewer", "warehouse", "dispatcher", "volunteer", "partner", "donor"});
    private JLabel nameerror;
    private JLabel contacterror;
    private JLabel limiterror;
    private JLabel volunteererror;
    private JLabel dayserror;

    public PartnersScreen(ReliefService service, MainWindow window) {
        super(service, window, "Partners & volunteers", "Manage partner organisations, register volunteers and assign roles.");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Partners", partnertab());
        tabs.addTab("Volunteers", volunteertab());
        tabs.addTab("User roles", roletab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel partnertab() {
        Form form = new Form();
        nameerror = form.addfield("Name", partnername);
        contacterror = form.addfield("Contact", contact);
        form.addwide(emergency);
        emergency.setOpaque(false);
        limiterror = form.addfield("Monthly limit (kits)", limit);
        JButton add = Theme.primary("Add partner");
        add.addActionListener(e -> addpartner());
        form.addbuttons(add);
        form.addfiller();

        JButton toggle = Theme.button("Activate / deactivate selected");
        toggle.addActionListener(e -> togglepartner());
        JPanel tablepanel = new JPanel(new BorderLayout(0, 8));
        tablepanel.setOpaque(false);
        tablepanel.add(Theme.scroll(partners), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(toggle);
        tablepanel.add(buttons, BorderLayout.SOUTH);
        return split(Theme.card("Partner organisations", tablepanel), Theme.card("Add partner", form));
    }

    private JPanel volunteertab() {
        Form form = new Form();
        volunteererror = form.addfield("Name", volunteername);
        JPanel daypanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        daypanel.setOpaque(false);
        String[] names = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (int i = 0; i < 7; i++) {
            days[i] = new JCheckBox(names[i]);
            days[i].setOpaque(false);
            daypanel.add(days[i]);
        }
        dayserror = form.addfield("Available days", daypanel);
        JButton add = Theme.primary("Register volunteer");
        add.addActionListener(e -> addvolunteer());
        form.addbuttons(add);
        form.addfiller();
        return split(Theme.card("Volunteers", Theme.scroll(volunteers)), Theme.card("Register volunteer", form));
    }

    private JPanel roletab() {
        Form form = new Form();
        form.addfield("User", usercombo);
        form.addfield("New role", rolecombo);
        JButton assign = Theme.primary("Assign role");
        assign.addActionListener(e -> assignrole());
        form.addbuttons(assign);
        form.addfiller();
        return split(Theme.card("Users", Theme.scroll(users)), Theme.card("Assign a role", form));
    }

    private JPanel split(JPanel left, JPanel right) {
        JPanel p = new JPanel(new BorderLayout(Theme.pad, 0));
        p.setBackground(Theme.background);
        p.setBorder(Theme.padding());
        p.add(left, BorderLayout.CENTER);
        right.setPreferredSize(new Dimension(400, 10));
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private void addpartner() {
        boolean ok = check(!partnername.getText().isBlank(), nameerror, "Name is required");
        ok = check(!contact.getText().isBlank(), contacterror, "Contact is required") && ok;
        int max = number(limit.getText());
        ok = check(max > 0, limiterror, "Monthly limit must be a number more than 0") && ok;
        if (!ok) {
            return;
        }
        String name = partnername.getText().trim();
        act(() -> service.addpartner(name, contact.getText().trim(), emergency.isSelected(), max), "Partner " + name + " added");
        partnername.setText("");
        contact.setText("");
        emergency.setSelected(false);
    }

    private void togglepartner() {
        Object name = Tables.selected(partners, 0);
        if (name == null) {
            window.warning("Select a partner first");
            return;
        }
        Object state = Tables.selected(partners, 4);
        boolean active = !"active".equals(state);
        act(() -> service.setpartneractive(name.toString(), active), name + (active ? " is now active" : " is now inactive"));
    }

    private void addvolunteer() {
        boolean ok = check(!volunteername.getText().isBlank(), volunteererror, "Name is required");
        String chosen = "";
        for (JCheckBox day : days) {
            if (day.isSelected()) {
                chosen = chosen.isEmpty() ? day.getText() : chosen + ";" + day.getText();
            }
        }
        ok = check(!chosen.isEmpty(), dayserror, "Pick at least one day") && ok;
        if (!ok) {
            return;
        }
        String name = volunteername.getText().trim();
        String picked = chosen;
        act(() -> service.registervolunteer(name, picked), "Volunteer " + name + " registered");
        volunteername.setText("");
        for (JCheckBox day : days) {
            day.setSelected(false);
        }
    }

    private void assignrole() {
        Object user = usercombo.getSelectedItem();
        if (user == null) {
            return;
        }
        String role = rolecombo.getSelectedItem().toString();
        act(() -> service.assignrole(user.toString(), role), user + " is now " + role);
    }

    @Override
    public void refresh() {
        List<Object[]> rows = new ArrayList<>();
        for (Partner p : service.viewpartners()) {
            rows.add(new Object[] {p.getname(), p.kind(), p.getcontact(), p.getmonthlylimit(), p.isactive() ? "active" : "inactive"});
        }
        Tables.fill(partners, rows);
        rows = new ArrayList<>();
        for (Volunteer v : service.viewvolunteers()) {
            rows.add(new Object[] {v.getid(), v.getname(), v.getdays().replace(";", ", "), v.isbusy() ? "busy" : "free"});
        }
        Tables.fill(volunteers, rows);
        rows = new ArrayList<>();
        Object chosen = usercombo.getSelectedItem();
        usercombo.removeAllItems();
        for (User u : service.viewusers()) {
            rows.add(new Object[] {u.getusername(), u.getname(), u.getrole(), u.getlink()});
            usercombo.addItem(u.getusername());
        }
        if (chosen != null) {
            usercombo.setSelectedItem(chosen);
        }
        Tables.fill(users, rows);
    }
}
