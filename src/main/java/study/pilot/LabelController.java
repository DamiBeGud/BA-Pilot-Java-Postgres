package study.pilot;

import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class LabelController {
    private final JdbcTemplate database;
    private final TokenGuard token;

    LabelController(JdbcTemplate database, TokenGuard token) {
        this.database = database;
        this.token = token;
    }

    @GetMapping("/health/live")
    Map<String, String> live() {
        return Map.of("status", "ok");
    }

    @GetMapping("/health/ready")
    Map<String, String> ready() {
        database.queryForList("SELECT 1 FROM batch_labels LIMIT 1");
        return Map.of("status", "ready");
    }

    @PostMapping("/labels")
    ResponseEntity<?> create(@RequestHeader(value = "Authorization", required = false) String auth,
                             @RequestBody LabelRequest label) {
        if (!token.accepts(auth)) return error(401, "unauthorized");
        if (!label.valid()) return error(400, "invalid_label");
        var rows = database.queryForList(
            "INSERT INTO batch_labels(reference, quantity, lane) VALUES (?, ?, ?) "
                + "ON CONFLICT DO NOTHING RETURNING reference, quantity, lane",
            label.reference(), label.quantity(), label.lane());
        return rows.isEmpty() ? error(409, "duplicate_reference") : ResponseEntity.status(201).body(rows.get(0));
    }

    @GetMapping("/labels/{reference}")
    ResponseEntity<?> read(@RequestHeader(value = "Authorization", required = false) String auth,
                           @PathVariable String reference) {
        if (!token.accepts(auth)) return error(401, "unauthorized");
        if (!LabelRequest.validReference(reference)) return error(400, "invalid_label");
        var rows = database.queryForList("SELECT reference, quantity, lane FROM batch_labels WHERE reference = ?", reference);
        return rows.isEmpty() ? error(404, "not_found") : ResponseEntity.ok(rows.get(0));
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<?> unavailable() {
        return error(503, "database_unavailable");
    }

    private static ResponseEntity<?> error(int status, String value) {
        return ResponseEntity.status(status).body(Map.of("error", value));
    }
}
