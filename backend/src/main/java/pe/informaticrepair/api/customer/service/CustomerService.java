package pe.informaticrepair.api.customer.service;

import pe.informaticrepair.api.customer.entity.Customer;

public interface CustomerService {

    /** Devuelve el cliente del chat o lo registra con los datos indicados. */
    Customer findOrCreate(long telegramChatId, String fullName, String phone);
}
