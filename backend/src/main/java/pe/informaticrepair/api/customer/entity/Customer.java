package pe.informaticrepair.api.customer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "telegram_chat_id", nullable = false, unique = true)
    private Long telegramChatId;

    @Column(nullable = false, length = 32)
    private String phone;

    protected Customer() {
    }

    public Customer(String fullName, Long telegramChatId, String phone) {
        this.fullName = fullName;
        this.telegramChatId = telegramChatId;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Long getTelegramChatId() {
        return telegramChatId;
    }

    public String getPhone() {
        return phone;
    }
}
