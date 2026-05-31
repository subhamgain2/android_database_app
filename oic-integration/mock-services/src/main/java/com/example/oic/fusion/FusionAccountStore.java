package com.example.oic.fusion;

import com.example.oic.fusion.model.FusionAccount;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class FusionAccountStore {

    private final ConcurrentHashMap<String, FusionAccount> byEmail = new ConcurrentHashMap<>();

    public FusionAccount save(FusionAccount account) {
        byEmail.put(account.emailAddress().toLowerCase(), account);
        return account;
    }

    public Optional<FusionAccount> findByEmail(String email) {
        return Optional.ofNullable(byEmail.get(email.toLowerCase()));
    }

    public List<FusionAccount> findAll() {
        return List.copyOf(byEmail.values());
    }
}
