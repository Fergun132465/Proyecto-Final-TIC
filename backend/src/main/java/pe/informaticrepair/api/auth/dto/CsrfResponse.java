package pe.informaticrepair.api.auth.dto;

public record CsrfResponse(String headerName, String token) {
}
