package ui;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;
import model.Message;
import proxy.ReliefService;

public class NotificationsScreen extends Screen {
    private final JTable table = Tables.make(new String[] {"Level", "To", "Message", "Time"}, 0, -1);

    public NotificationsScreen(ReliefService service, MainWindow window) {
        super(service, window, "Notifications", "Messages for you, your role or your organisation. Critical alerts are shown first.");
        Tables.widths(table, 90, 180, 600, 150);
        add(Theme.card(null, Theme.scroll(table)), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        List<Message> messages = service.viewnotifications();
        String[] order = {"critical", "warning", "info"};
        List<Object[]> rows = new ArrayList<>();
        for (String level : order) {
            for (int i = messages.size() - 1; i >= 0; i--) {
                Message m = messages.get(i);
                if (m.getlevel().equals(level)) {
                    rows.add(new Object[] {m.getlevel(), m.getto(), m.gettext(), m.gettime()});
                }
            }
        }
        Tables.fill(table, rows);
    }
}
