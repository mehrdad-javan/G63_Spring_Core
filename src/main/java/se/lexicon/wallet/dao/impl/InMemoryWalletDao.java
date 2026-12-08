package se.lexicon.wallet.dao.impl;

import org.springframework.stereotype.Repository;
import se.lexicon.wallet.dao.WalletDao;
import se.lexicon.wallet.model.Wallet;

import java.util.*;

@Repository
public class InMemoryWalletDao implements WalletDao {

    private final Map<String, Wallet> storage = new HashMap<>();

    @Override
    public Wallet save(Wallet wallet) {
        wallet.setWalletId(UUID.randomUUID().toString());
        storage.put(wallet.getWalletId(), wallet);
        return wallet;
    }

    @Override
    public Optional<Wallet> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Wallet> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void update(Wallet wallet) {
        storage.put(wallet.getWalletId(), wallet); // Replace the existing wallet
    }

}
