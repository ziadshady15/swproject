package app;

import javax.swing.SwingUtilities;
import model.User;
import proxy.RealReliefService;
import proxy.ReliefService;
import proxy.SecureReliefService;
import storage.DataStore;
import ui.LoginWindow;
import ui.Theme;

public class Main {

    public static final String notice = "Prototype with fictional data. Not a live emergency-response service.";

    private static DataStore store;

    public static ReliefService login(DataStore store, String username, String password) {
        User user = store.login(username, password);
        if (user == null) {
            return null;
        }
        return new SecureReliefService(new RealReliefService(store, user), user);
    }

    public static ReliefService login(String username, String password) {
        return login(store, username, password);
    }

    public static void main(String[] args) {
        store = new DataStore("data", "data/import");
        SwingUtilities.invokeLater(() -> {
            Theme.setup();
            new LoginWindow().setVisible(true);
        });
    }
}
