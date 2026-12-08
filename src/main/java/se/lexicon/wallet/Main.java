package se.lexicon.wallet;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import se.lexicon.wallet.config.AnnotationAppConfig;
import se.lexicon.wallet.config.JavaAppConfig;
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


        //ApplicationContext context = new AnnotationConfigApplicationContext(AnnotationAppConfig.class);
        ApplicationContext context = new AnnotationConfigApplicationContext(JavaAppConfig.class);
        WalletService walletService = context.getBean(WalletServiceImpl.class);

        // Initialize Wallet.
        Wallet walletData = new Wallet(new BigDecimal("500.00"));

        Wallet createdWallet = walletService.create(walletData);

        // Make a deposit
        IO.println("Before Deposit: " + createdWallet);
        IO.println(walletService.depositTransaction(createdWallet.getWalletId(), new BigDecimal("1000.00")));
    }
}
