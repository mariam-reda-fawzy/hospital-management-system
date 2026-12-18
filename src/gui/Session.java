package gui;

/** Who is using the application right now. */
public record Session(String userName, Role role) {
}
