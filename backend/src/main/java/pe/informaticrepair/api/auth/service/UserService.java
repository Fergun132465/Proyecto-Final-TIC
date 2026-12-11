package pe.informaticrepair.api.auth.service;

import java.util.Optional;
import pe.informaticrepair.api.auth.entity.AppUser;

public interface UserService {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    AppUser create(String fullName, String email, String passwordHash);
}
