package se.lexicon.wallet.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import se.lexicon.wallet.dao.TransactionDao;
import se.lexicon.wallet.dao.WalletDao;
import se.lexicon.wallet.dao.impl.InMemoryTransactionDao;
import se.lexicon.wallet.dao.impl.InMemoryWalletDao;
import se.lexicon.wallet.service.WalletService;
import se.lexicon.wallet.service.impl.WalletServiceImpl;

@Configuration
@PropertySource("classpath:application.properties")
public class JavaAppConfig {


    @Bean
    public WalletDao walletDao() {
        return new InMemoryWalletDao();
    }

    @Bean
    public TransactionDao transactionDao() {
        return new InMemoryTransactionDao();
    }

    @Bean
    public WalletLimitConfig walletLimitConfig() {
        return new WalletLimitConfig();
    }

    @Bean
    public WalletService walletService() {
        return new WalletServiceImpl(walletDao(), transactionDao(), walletLimitConfig());
    }

}
