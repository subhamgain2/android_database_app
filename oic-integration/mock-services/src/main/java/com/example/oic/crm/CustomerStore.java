package com.example.oic.crm;

import com.example.oic.crm.model.Customer;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class CustomerStore {

    private final ConcurrentHashMap<String, Customer> byEmail = new ConcurrentHashMap<>();

    public Customer save(Customer customer) {
        byEmail.put(customer.email().toLowerCase(), customer);
        return customer;
    }

    public Optional<Customer> findByEmail(String email) {
        return Optional.ofNullable(byEmail.get(email.toLowerCase()));
    }

    public List<Customer> findAll() {
        return List.copyOf(byEmail.values());
    }
}
