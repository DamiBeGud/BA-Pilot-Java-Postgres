package study.pilot;

import java.util.regex.Pattern;

record LabelRequest(String reference, Integer quantity, String lane) {
    private static final Pattern REFERENCE = Pattern.compile("[A-Z][A-Z0-9-]{2,23}");

    static boolean validReference(String reference) {
        return reference != null && REFERENCE.matcher(reference).matches();
    }

    boolean valid() {
        return validReference(reference) && quantity != null && quantity >= 1 && quantity <= 50
                && ("north".equals(lane) || "south".equals(lane));
    }
}
