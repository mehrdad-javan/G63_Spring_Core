package se.lexicon.wallet.dao.impl;

import org.springframework.stereotype.Repository;
import se.lexicon.wallet.dao.TransactionDao;
import se.lexicon.wallet.model.Transaction;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class InMemoryTransactionDao implements TransactionDao {

    public Map<String, Transaction> storage = new HashMap<>();

    @Override
    public Transaction save(Transaction transaction) {
        transaction.setTransactionId(UUID.randomUUID().toString());
        storage.put(transaction.getTransactionId(), transaction);
        return transaction;
    }

    @Override
    public Optional<Transaction> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Transaction> findByWalletId(String walletId) {
        return storage.values().stream()
                .filter(tx -> tx.getWalletId().equals(walletId))
                .collect(Collectors.toList());
    }

    public List<Transaction> findAll() {
        return new ArrayList<>(storage.values());
    }

}
