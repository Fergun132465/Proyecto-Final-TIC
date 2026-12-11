package pe.informaticrepair.api.incident.repository;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.informaticrepair.api.incident.entity.Incident;
import pe.informaticrepair.api.incident.enums.IncidentStatus;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    @EntityGraph(attributePaths = "customer")
    Optional<Incident> findByTrackingCode(String trackingCode);

    @EntityGraph(attributePaths = "customer")
    Optional<Incident> findByTelegramUpdateIdAndCustomerTelegramChatId(Long updateId, Long chatId);

    /** Busca por código, nombre del cliente o descripción. {@code pattern} ya viene escapado con {@code !}. */
    @EntityGraph(attributePaths = "customer")
    @Query("""
            select i from Incident i
            where (:status is null or i.status = :status)
              and (:term = '' or i.trackingCode ilike :pattern escape '!'
                   or i.customer.fullName ilike :pattern escape '!'
                   or i.description ilike :pattern escape '!')
            order by i.createdAt desc, i.id desc
            """)
    Slice<Incident> search(@Param("status") IncidentStatus status, @Param("term") String term,
                           @Param("pattern") String pattern, Pageable pageable);

    /** Bloquea la incidencia ({@code FOR UPDATE}) mientras se cambia su estado. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Incident i where i.trackingCode = :code")
    Optional<Incident> lockByTrackingCode(@Param("code") String code);

    /** Últimas incidencias del chat, para que el cliente consulte su estado sin recordar el código. */
    List<Incident> findTop5ByCustomerTelegramChatIdOrderByCreatedAtDescIdDesc(Long chatId);

    /**
     * Siguiente incidencia por diagnosticar: pendiente, o reclamada hace más de {@code cutoff} (el agente
     * que la tomó nunca respondió). Salta las filas bloqueadas por otra transacción.
     */
    @Query(value = """
            SELECT * FROM incidents
            WHERE ai_state = 'PENDIENTE' OR (ai_state = 'PROCESANDO' AND ai_claimed_at < :cutoff)
            ORDER BY id LIMIT 1 FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Incident> findNextForDiagnosis(@Param("cutoff") Instant cutoff);

    @Query("select i.status as label, count(i) as total from Incident i group by i.status order by i.status")
    List<StatusCount> countByStatus();

    @Query("""
            select i.category as label, count(i) as total from Incident i
            where i.category is not null
            group by i.category order by count(i) desc, i.category
            """)
    List<CategoryCount> topCategories(Pageable pageable);

    interface StatusCount {
        IncidentStatus getLabel();

        long getTotal();
    }

    interface CategoryCount {
        String getLabel();

        long getTotal();
    }
}
