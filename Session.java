package hms;

/** Remembers the signed-in user so screens can check their role. */
public final class Session {
    private static String[] currentUser;   // id, name, role, username, password

    private Session() { }

    public static void start(String[] user) { currentUser = user; }
    public static void end()                { currentUser = null; }

    public static String getName() { return currentUser == null ? "" : currentUser[1]; }
    public static String getRole() { return currentUser == null ? "" : currentUser[2]; }

    public static boolean isAdmin() {
        return "Admin".equalsIgnoreCase(getRole());
    }
}