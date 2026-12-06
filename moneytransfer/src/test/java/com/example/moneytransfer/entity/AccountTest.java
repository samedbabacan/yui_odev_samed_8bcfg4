package com.example.moneytransfer.entity;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    private Account newAccount(String balance) {
        return new Account(new Customer("Samed"), new BigDecimal(balance));
    }

    @Test
    void deposit_increasesBalance() {
        Account account = newAccount("100");
        account.deposit(new BigDecimal("50"));
        assertThat(account.getBalance()).isEqualByComparingTo("150");
    }

    @Test
    void withdraw_decreasesBalance() {
        Account account = newAccount("100");
        account.withdraw(new BigDecimal("50"));
        assertThat(account.getBalance()).isEqualByComparingTo("50");
    }

    @Test
    void withdraw_insufficientBalance_throws() {
        Account account = newAccount("50");
        assertThatThrownBy(() -> account.withdraw(new BigDecimal("80")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Yetersiz bakiye");
        assertThat(account.getBalance()).isEqualByComparingTo("50");
    }

    @Test
    void withdraw_inactiveAccount_throws() {
        Account account = newAccount("100");
        account.deactivate();
        assertThatThrownBy(() -> account.withdraw(new BigDecimal("10")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pasif hesaptan para çekilemez");
    }
}