package gui;

import gui.shell.LoginFrame;
import gui.theme.Theme;

import javax.swing.SwingUtilities;

/** Entry point of the graphical application. */
public final class
App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            AppContext context = new AppContext();
            if (!context.load()) {
                // First run (no data folder yet): start with sample records and save them.
                // Delete the data folder to start over from these samples.
                DemoData.seed(context);
                context.save();
            }
            context.enableAutosave();
            new LoginFrame(context).setVisible(true);
        });
    }
}
