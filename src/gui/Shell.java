package gui;

import gui.components.Toaster;

import java.awt.Window;

/** What a screen may ask of the main window it lives in. */
public interface Shell {

    AppContext context();

    Session session();

    Toaster toaster();

    void navigate(NavItem item);

    Window window();
}
