package pe.informaticrepair.api.auth.service.impl;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.informaticrepair.api.auth.entity.AppUser;
import pe.informaticrepair.api.auth.repository.AppUserRepository;
import pe.informaticrepair.api.auth.service.UserService;

@Service
public class UserServiceImpl implements UserService {
    private final AppUserRepository users;

    public UserServiceImpl(AppUserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AppUser> findByEmail(String email) {
        return users.findByEmailIgnoreCase(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return users.existsByEmailIgnoreCase(email);
    }

    @Override
    @Transactional
    public AppUser create(String fullName, String email, String passwordHash) {
        return users.save(new AppUser(fullName, email, passwordHash));
    }
}
