package gui.screens;

import gui.AppContext;
import gui.Shell;
import gui.components.Toaster;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Window;

/** Base class of every module screen shown in the main window. */
public abstract class ScreenPanel extends JPanel {

    protected final Shell shell;
    protected final AppContext ctx;

    protected ScreenPanel(Shell shell) {
        super(new BorderLayout(0, 18));
        this.shell = shell;
        this.ctx = shell.context();
        setOpaque(false);
        setBorder(new EmptyBorder(2, 24, 22, 24));
    }

    public abstract String title();

    public abstract String subtitle();

    /** Re-reads data from the backend; called every time the screen is shown. */
    public abstract void refresh();

    protected Window owner() {
        return shell.window();
    }

    protected Toaster toast() {
        return shell.toaster();
    }
}
