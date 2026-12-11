package pe.informaticrepair.api.incident.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.informaticrepair.api.incident.entity.IncidentHistory;

public interface IncidentHistoryRepository extends JpaRepository<IncidentHistory, Long> {

    @EntityGraph(attributePaths = "user")
    List<IncidentHistory> findByIncidentTrackingCodeOrderByCreatedAtDescIdDesc(String trackingCode);
}
