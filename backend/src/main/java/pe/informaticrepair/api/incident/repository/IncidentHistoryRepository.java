package pe.informaticrepair.api.incident.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.informaticrepair.api.incident.entity.IncidentHistory;

public interface IncidentHistoryRepository extends JpaRepository<IncidentHistory, Long> {

    /** Últimos movimientos de todas las incidencias, del más reciente al más antiguo. */
    @EntityGraph(attributePaths = {"user", "incident", "incident.customer"})
    List<IncidentHistory> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = "user")
    List<IncidentHistory> findByIncidentTrackingCodeOrderByCreatedAtDescIdDesc(String trackingCode);
}
