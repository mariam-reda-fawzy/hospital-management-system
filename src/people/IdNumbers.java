package people;

/** Reads the number at the end of an ID such as "P0007", "DOC012" or "MED-0003". */
public final class IdNumbers {

    private IdNumbers() {
    }

    /** Returns the trailing number of the ID, or 0 if it has none. */
    public static int suffix(String id) {
        if (id == null) {
            return 0;
        }
        int end = id.length();
        int start = end;
        while (start > 0 && Character.isDigit(id.charAt(start - 1))) {
            start--;
        }
        if (start == end) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(start, end));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
