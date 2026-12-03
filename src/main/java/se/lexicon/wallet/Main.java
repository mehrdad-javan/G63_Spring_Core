package se.lexicon.wallet;

import se.lexicon.wallet.dao.TransactionDao;
import se.lexicon.wallet.dao.WalletDao;
import se.lexicon.wallet.dao.impl.InMemoryTransactionDao;
import se.lexicon.wallet.dao.impl.InMemoryWalletDao;
import se.lexicon.wallet.model.Wallet;
import se.lexicon.wallet.service.WalletService;
import se.lexicon.wallet.service.impl.WalletServiceImpl;

import java.math.BigDecimal;

public class Main {
    static void main() {

        // Initialize DAOs
        WalletDao walletDao = new InMemoryWalletDao();
        TransactionDao transactionDao = new InMemoryTransactionDao();

        // Initialize Service and inject DAOs = tightly coupled
        WalletService walletService = new WalletServiceImpl(walletDao, transactionDao);

        // Initialize Wallet.
        Wallet walletData = new Wallet(new BigDecimal("500.00"));

        Wallet createdWallet = walletService.create(walletData);

        // Make a deposit
        IO.println("Before Deposit: " + createdWallet);
        IO.println(walletService.depositTransaction(createdWallet.getWalletId(), new BigDecimal("1000.00")));
    }
}
