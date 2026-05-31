package com.example.oic.crm;

import com.example.oic.crm.model.Customer;
import com.example.oic.crm.model.CustomerUpsert;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerStore customerStore;

    public CustomerService(CustomerStore customerStore) {
        this.customerStore = customerStore;
    }

    public Customer upsert(CustomerUpsert request) {
        String segment = request.segment() != null ? request.segment() : "STANDARD";
        return customerStore.findByEmail(request.email())
                .map(existing -> customerStore.save(new Customer(
                        existing.customerId(),
                        request.email(),
                        request.fullName(),
                        request.externalReference(),
                        segment,
                        Instant.now())))
                .orElseGet(() -> customerStore.save(new Customer(
                        "CUS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                        request.email(),
                        request.fullName(),
                        request.externalReference(),
                        segment,
                        Instant.now())));
    }

    public Customer getByEmail(String email) {
        return customerStore.findByEmail(email)
                .orElseThrow(() -> new CustomerNotFoundException(email));
    }

    public List<Customer> list() {
        return customerStore.findAll();
    }
}
