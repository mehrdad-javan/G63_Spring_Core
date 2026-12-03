package se.lexicon.wallet.service.impl;

import se.lexicon.wallet.dao.TransactionDao;
import se.lexicon.wallet.dao.WalletDao;
import se.lexicon.wallet.model.Transaction;
import se.lexicon.wallet.model.TransactionType;
import se.lexicon.wallet.model.Wallet;
import se.lexicon.wallet.service.WalletService;

import java.math.BigDecimal;

public class WalletServiceImpl implements WalletService {
    private WalletDao walletDao;
    private TransactionDao transactionDao;


    public WalletServiceImpl(WalletDao walletDao, TransactionDao transactionDao) {
        this.walletDao = walletDao;
        this.transactionDao = transactionDao;
    }


    @Override
    public Wallet create(Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Wallet object cannot be null.");
        }
        return walletDao.save(wallet);
    }

    @Override
    public Wallet depositTransaction(String walletId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        Wallet wallet = walletDao.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException(walletId));


        wallet.deposit(amount);
        walletDao.update(wallet);
        transactionDao.save(new Transaction(walletId, TransactionType.DEPOSIT, amount));
        return wallet;
    }

    @Override
    public Wallet withdrawTransaction(String walletId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        Wallet wallet = walletDao.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException(walletId));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        wallet.withdraw(amount);
        walletDao.update(wallet);
        transactionDao.save(new Transaction(walletId, TransactionType.WITHDRAW, amount));

        return wallet;
    }

    @Override
    public Wallet findWalletInfoById(String walletId) {
        return walletDao.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException(walletId));
    }
}
