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

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public class IdempotentTransferTest {

    @Autowired TransferService transferService;
    @Autowired TestData data;

    @Test
    void sameKeyMovesMoneyOnce() {
        User alice = data.newUser();
        Account a = data.newAccount(alice, "100.00");
        Account b = data.newAccount(data.newUser(), "0.00");
        String key = UUID.randomUUID().toString();

        MoneyTransaction first = transferService.transfer(alice.getId(), a.getAccountNumber(), b.getAccountNumber(), Money.of("30.00"), key);
        MoneyTransaction second = transferService.transfer(alice.getId(), a.getAccountNumber(), b.getAccountNumber(), Money.of("30.00"), key);

        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(data.balanceOf(a)).isEqualTo(Money.of("70.00"));
        assertThat(data.balanceOf(b)).isEqualTo(Money.of("30.00"));
    }

    @Test
    void sameKeyWithDifferentAmountIsRejected() {
        User alice = data.newUser();
        Account a = data.newAccount(alice, "100.00");
        Account b = data.newAccount(data.newUser(), "0.00");
        String key = UUID.randomUUID().toString();

        transferService.transfer(alice.getId(), a.getAccountNumber(), b.getAccountNumber(), Money.of("30.00"), key);

        assertThatThrownBy(() -> transferService.transfer(
                alice.getId(), a.getAccountNumber(), b.getAccountNumber(), Money.of("31.00"), key))
                .isInstanceOf(IdempotencyKeyReuseException.class);
    }

    @Test
    void tenSimultaneousRetriesWithOneKeyMoveMoneyOnce() throws Exception {
        User alice = data.newUser();
        Account a = data.newAccount(alice, "100.00");
        Account b = data.newAccount(data.newUser(), "0.00");
        String key = UUID.randomUUID().toString();

        Parallel.run(10, i -> transferService.transfer(
                alice.getId(), a.getAccountNumber(), b.getAccountNumber(), Money.of("30.00"), key));

        assertThat(data.balanceOf(a)).isEqualTo(Money.of("70.00"));
        assertThat(data.balanceOf(b)).isEqualTo(Money.of("30.00"));
    }
}
