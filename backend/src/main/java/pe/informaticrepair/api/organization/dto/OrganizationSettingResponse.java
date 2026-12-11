package pe.informaticrepair.api.organization.dto;

import java.time.Instant;

public record OrganizationSettingResponse(Long id, String title, String content, int sortOrder, boolean active,
                                          Instant createdAt, Instant updatedAt) {
}
