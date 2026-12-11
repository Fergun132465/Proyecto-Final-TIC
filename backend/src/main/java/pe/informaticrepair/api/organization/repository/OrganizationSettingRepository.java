package pe.informaticrepair.api.organization.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.informaticrepair.api.organization.entity.OrganizationSetting;

public interface OrganizationSettingRepository extends JpaRepository<OrganizationSetting, Long> {

    List<OrganizationSetting> findAllByOrderBySortOrderAscIdAsc();

    List<OrganizationSetting> findByActiveTrueOrderBySortOrderAscIdAsc();

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);
}
