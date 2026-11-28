package study.pilot;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContractsTest {
    @Test
    void rejectsMissingAndWrongBearerValues() {
        assertThrows(IllegalArgumentException.class, () -> new TokenGuard(null));
        var token = new TokenGuard("synthetic-test-credential");
        assertFalse(token.accepts(null));
        assertFalse(token.accepts("Bearer incorrect"));
        assertTrue(token.accepts("Bearer synthetic-test-credential"));
    }

    @Test
    void validatesReferenceQuantityAndLane() {
        assertTrue(new LabelRequest("BATCH-5", 50, "south").valid());
        assertFalse(new LabelRequest("batch-5", 50, "south").valid());
        assertFalse(new LabelRequest("BATCH-5", 51, "south").valid());
        assertFalse(new LabelRequest("BATCH-5", 1, "west").valid());
        assertFalse(new LabelRequest("BATCH-5", null, null).valid());
    }
}
