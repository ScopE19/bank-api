package scope.dev.bank.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import scope.dev.bank.TestcontainersConfiguration;
import scope.dev.bank.account.Account;
import scope.dev.bank.common.Money;
import scope.dev.bank.support.Parallel;
import scope.dev.bank.support.TestData;
import scope.dev.bank.user.User;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class TransferConcurrencyTest {

    @Autowired TransferService transferService;
    @Autowired TestData data;

    @Test
    void parallelTransfersInOneDirectionNeverLoseMoney() throws Exception {
        User alice = data.newUser();
        User bob = data.newUser();
        Account a = data.newAccount(alice, "1000.00");
        Account b = data.newAccount(bob, "0.00");

        Parallel.run(20, i -> transferService.transfer(
                alice.getId(), a.getAccountNumber(), b.getAccountNumber(), Money.of("10.00"), null));

        assertThat(data.balanceOf(a)).isEqualTo(Money.of("800.00"));
        assertThat(data.balanceOf(b)).isEqualTo(Money.of("200.00"));

    }

    @Test
    void parallelTransfersInBothDirectionsDoNotDeadlockAndConserveMoney() throws Exception {
        User alice = data.newUser();
        User bob = data.newUser();
        Account a = data.newAccount(alice, "500.00");
        Account b = data.newAccount(bob, "500.00");

        Parallel.run(40, i -> {
            if (i % 2 == 0) {
                transferService.transfer(alice.getId(), a.getAccountNumber(), b.getAccountNumber(), Money.of("5.00"), null);
            } else {
                transferService.transfer(bob.getId(), b.getAccountNumber(), a.getAccountNumber(), Money.of("5.00"), null);
            }
        });

        assertThat(data.balanceOf(a).plus(data.balanceOf(b))).isEqualTo(Money.of("1000.00"));
        assertThat(data.balanceOf(a)).isEqualTo(Money.of("500.00"));
    }
    
}
