package com.example.oic.crm;

import com.example.oic.crm.model.Customer;
import com.example.oic.crm.model.CustomerUpsert;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/crm")
public class CrmCustomerController {

    private final CustomerService customerService;

    public CrmCustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.CREATED)
    public Customer upsert(@Valid @RequestBody CustomerUpsert request) {
        return customerService.upsert(request);
    }

    @GetMapping("/customers")
    public List<Customer> list() {
        return customerService.list();
    }

    @GetMapping("/customers/by-email")
    public Customer byEmail(@RequestParam String email) {
        return customerService.getByEmail(email);
    }
}
