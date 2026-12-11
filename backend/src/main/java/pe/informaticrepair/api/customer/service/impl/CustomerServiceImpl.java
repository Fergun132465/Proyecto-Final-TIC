package pe.informaticrepair.api.customer.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import pe.informaticrepair.api.customer.entity.Customer;
import pe.informaticrepair.api.customer.repository.CustomerRepository;
import pe.informaticrepair.api.customer.service.CustomerService;

@Service
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customers;

    public CustomerServiceImpl(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    @Transactional
    public Customer findOrCreate(long telegramChatId, String fullName, String phone) {
        return customers.findByTelegramChatId(telegramChatId).orElseGet(() -> {
            if (!StringUtils.hasText(fullName) || !StringUtils.hasText(phone)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica el nombre y teléfono del cliente.");
            }
            Long id = customers.upsertByTelegramChatId(fullName.strip(), telegramChatId, phone.strip());
            return customers.getReferenceById(id);
        });
    }
}
