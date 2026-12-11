package pe.informaticrepair.api.incident.infrastructure;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.informaticrepair.api.incident.api.IncidentResponse;
import pe.informaticrepair.api.incident.domain.DeviceType;
import pe.informaticrepair.api.incident.domain.IncidentPriority;
import pe.informaticrepair.api.incident.domain.IncidentStatus;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class IncidentRepository {
    private static final String SELECT = """
            SELECT i.*, c.full_name, c.phone, c.telegram_chat_id
            FROM incidents i JOIN customers c ON c.id = i.customer_id
            """;

    private final JdbcClient jdbc;
    private final JsonMapper json;

    public IncidentRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public Optional<Long> insert(long customerId, String trackingCode, DeviceType deviceType, String brand,
                                 String model, String description, Long updateId, boolean analyze) {
        return jdbc.sql("""
                INSERT INTO incidents (customer_id, tracking_code, device_type, device_brand, device_model,
                                       description, telegram_update_id, ai_state)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (telegram_update_id) DO NOTHING
                RETURNING id
                """).params(customerId, trackingCode, deviceType.name(), brand, model, description, updateId,
                            analyze ? "PENDIENTE" : "NO_CONFIGURADA")
                .query(Long.class).optional();
    }

    public void addHistory(long id, String actor, IncidentStatus previous, IncidentStatus next, String observation) {
        jdbc.sql("""
                INSERT INTO incident_history (incident_id, user_id, previous_status, new_status, observation)
                VALUES (?, (SELECT id FROM users WHERE lower(email) = lower(?)), ?, ?, ?)
                """).params(id, actor, previous == null ? null : previous.name(), next.name(), observation).update();
    }

    public IncidentResponse findById(long id) {
        return jdbc.sql(SELECT + " WHERE i.id = ?").param(id).query(mapper()).single();
    }

    public Optional<IncidentResponse> findByCode(String code) {
        return jdbc.sql(SELECT + " WHERE i.tracking_code = ?").param(code).query(mapper()).optional();
    }

    public Optional<IncidentResponse> findByUpdate(long updateId, long chatId) {
        return jdbc.sql(SELECT + " WHERE i.telegram_update_id = ? AND c.telegram_chat_id = ?")
                .params(updateId, chatId).query(mapper()).optional();
    }

    public Optional<CustomerStatus> statusForChat(String code, long chatId) {
        return jdbc.sql(SELECT + " WHERE i.tracking_code = ? AND c.telegram_chat_id = ?")
                .params(code, chatId)
                .query((rs, row) -> new CustomerStatus(rs.getString("tracking_code"), status(rs),
                        instant(rs.getTimestamp("updated_at")))).optional();
    }

    public List<IncidentResponse> search(String term, IncidentStatus status, int limit, long offset) {
        String pattern = "%" + term.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return jdbc.sql(SELECT + """
                WHERE (:status = '' OR i.status = :status)
                  AND (:term = '' OR i.tracking_code ILIKE :pattern ESCAPE '!'
                      OR c.full_name ILIKE :pattern ESCAPE '!' OR i.description ILIKE :pattern ESCAPE '!')
                ORDER BY i.created_at DESC, i.id DESC LIMIT :limit OFFSET :offset
                """)
                .param("status", status == null ? "" : status.name()).param("term", term)
                .param("pattern", pattern).param("limit", limit).param("offset", offset)
                .query(mapper()).list();
    }

    public Optional<LockedIncident> lock(String code) {
        return jdbc.sql(SELECT + " WHERE i.tracking_code = ? FOR UPDATE OF i").param(code)
                .query((rs, row) -> new LockedIncident(rs.getLong("id"), rs.getLong("telegram_chat_id"), status(rs)))
                .optional();
    }

    public void update(long id, IncidentStatus next) {
        jdbc.sql("UPDATE incidents SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?")
                .params(next.name(), id).update();
    }

    public List<HistoryEntry> history(String code) {
        return jdbc.sql("""
                SELECT h.*, u.email FROM incident_history h
                JOIN incidents i ON i.id = h.incident_id
                LEFT JOIN users u ON u.id = h.user_id
                WHERE i.tracking_code = ? ORDER BY h.created_at DESC, h.id DESC
                """).param(code).query((rs, row) -> new HistoryEntry(rs.getString("previous_status"),
                rs.getString("new_status"), rs.getString("observation"), rs.getString("email"),
                instant(rs.getTimestamp("created_at")))).list();
    }

    public List<Count> statusCounts() {
        return jdbc.sql("SELECT status, count(*) AS count FROM incidents GROUP BY status ORDER BY status")
                .query((rs, row) -> new Count(rs.getString("status"), rs.getLong("count"))).list();
    }

    public List<Count> topCategories() {
        return jdbc.sql("""
                SELECT category, count(*) AS count FROM incidents WHERE category IS NOT NULL
                GROUP BY category ORDER BY count DESC, category LIMIT 10
                """).query((rs, row) -> new Count(rs.getString("category"), rs.getLong("count"))).list();
    }

    public Optional<DiagnosisJob> nextDiagnosis() {
        return jdbc.sql("""
                SELECT id, device_type, description FROM incidents WHERE ai_state = 'PENDIENTE'
                ORDER BY id LIMIT 1 FOR UPDATE SKIP LOCKED
                """).query((rs, row) -> new DiagnosisJob(rs.getLong("id"),
                DeviceType.valueOf(rs.getString("device_type")), rs.getString("description"))).optional();
    }

    public void completeDiagnosis(long id, String category, IncidentPriority priority, List<String> causes,
                                  List<String> recommendations, long millis) {
        jdbc.sql("""
                UPDATE incidents SET category = ?, priority = ?, ai_possible_causes = CAST(? AS jsonb),
                    ai_recommendations = CAST(? AS jsonb), ai_state = 'COMPLETADA', ai_processing_ms = ?
                WHERE id = ?
                """).params(category, priority.name(), json.writeValueAsString(causes),
                            json.writeValueAsString(recommendations), millis, id).update();
    }

    public void failDiagnosis(long id, long millis) {
        jdbc.sql("UPDATE incidents SET ai_state = 'FALLIDA', ai_processing_ms = ? WHERE id = ?")
                .params(millis, id).update();
    }

    private RowMapper<IncidentResponse> mapper() {
        return (rs, row) -> {
            String priority = rs.getString("priority");
            return new IncidentResponse(rs.getString("tracking_code"), DeviceType.valueOf(rs.getString("device_type")),
                    rs.getString("device_brand"), rs.getString("device_model"), rs.getString("description"),
                    rs.getString("category"), priority == null ? null : IncidentPriority.valueOf(priority),
                    status(rs), instant(rs.getTimestamp("created_at")), instant(rs.getTimestamp("updated_at")),
                    rs.getString("full_name"), rs.getString("phone"), rs.getString("ai_state"),
                    rs.getObject("ai_processing_ms", Long.class), strings(rs.getString("ai_possible_causes")),
                    strings(rs.getString("ai_recommendations")));
        };
    }

    private List<String> strings(String value) {
        return value == null ? List.of() : json.readValue(value, new TypeReference<List<String>>() {});
    }

    private static IncidentStatus status(ResultSet rs) throws SQLException {
        return IncidentStatus.valueOf(rs.getString("status"));
    }

    private static Instant instant(Timestamp timestamp) {
        return timestamp.toInstant();
    }

    public record LockedIncident(long id, long chatId, IncidentStatus status) {}
    public record CustomerStatus(String trackingCode, IncidentStatus status, Instant updatedAt) {}
    public record HistoryEntry(String previousStatus, String newStatus, String observation, String actor,
                               Instant createdAt) {}
    public record Count(String label, long count) {}
    public record DiagnosisJob(long id, DeviceType deviceType, String description) {}
}
