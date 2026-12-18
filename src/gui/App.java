package gui;

import gui.shell.LoginFrame;
import gui.theme.Theme;

import javax.swing.SwingUtilities;

/** Entry point of the graphical application. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            AppContext context = new AppContext();
            DemoData.seed(context);
            new LoginFrame(context).setVisible(true);
        });
    }
}
