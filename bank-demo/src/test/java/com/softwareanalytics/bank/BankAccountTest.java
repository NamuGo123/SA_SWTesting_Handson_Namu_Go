package com.softwareanalytics.bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for BankAccount (~70% coverage).
 * Intentionally leaves some paths uncovered for Software Analytics course exercise.
 */
@DisplayName("BankAccount Tests")
class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount("Alice", 100.0);
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("invalid arguments for owner and balance")
        void constructorWithInvalidArguments() {
            IllegalArgumentException ex1 = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount(null, 250.50)
            );
            IllegalArgumentException ex2 = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount("", 250.50)
            );
            IllegalArgumentException ex3 = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount("Bob", -1)
            );
            assertEquals("owner cannot be null", ex1.getMessage());
            assertEquals("owner cannot be blank", ex2.getMessage());
            assertEquals("initial balance cannot be negative", ex3.getMessage());
        }

        @Test
        @DisplayName("valid arguments: asserts owner, balance, and isFrozen")
        void constructorWithValidArguments() {
            BankAccount acc = new BankAccount("Bob", 250.50);

            assertEquals("Bob", acc.getOwner());
            assertEquals(250.50, acc.getBalance());
            assertFalse(acc.isFrozen());
        }
    }

    @Nested
    @DisplayName("deposit")
    class DepositTests {

        @Test
        @DisplayName("happy path: exact balance after deposit")
        void depositHappyPath() {
            account.deposit(50.0);

            assertEquals(150.0, account.getBalance());
        }

        @Test
        @DisplayName("multiple times: exact cumulative balance")
        void depositMultipleTimes() {
            account.deposit(25.0);
            account.deposit(75.0);
            account.deposit(10.0);

            assertEquals(210.0, account.getBalance());
        }

        @Test
        @DisplayName("frozen account: throws IllegalStateException")
        void depositFrozenAccount() {
            account.freeze();
            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    () -> account.deposit(25.0)
            );
            assertEquals("account is frozen", ex.getMessage());
        }

        @Test
        @DisplayName("zero amount: throws IllegalArgumentException")
        void depositZeroAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.deposit(0.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }

        @Test
        @DisplayName("negative amount: throws IllegalArgumentException")
        void depositNegativeAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.deposit(-1.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }

    }

    @Nested
    @DisplayName("withdraw")
    class WithdrawTests {

        @Test
        @DisplayName("happy path: exact balance after withdrawal")
        void withdrawHappyPath() {
            account.withdraw(30.0);

            assertEquals(70.0, account.getBalance());
        }

        @Test
        @DisplayName("exact balance to zero")
        void withdrawExactBalanceToZero() {
            account.withdraw(100.0);

            assertEquals(0.0, account.getBalance());
        }

        @Test
        @DisplayName("frozen account: throws IllegalStateException")
        void withdrawFrozenAccount() {
            account.deposit(1.0);
            account.freeze();
            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    () -> account.withdraw(1.0)
            );
            assertEquals("account is frozen", ex.getMessage());
        }

        @Test
        @DisplayName("insufficient funds: throws IllegalArgumentException")
        void withdrawInsufficientFunds() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(150.0)
            );
            assertEquals("insufficient funds", ex.getMessage());
        }

        @Test
        @DisplayName("zero amount: throws IllegalArgumentException")
        void withdrawZeroAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(0.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }
        
        @Test
        @DisplayName("negative amount: throws IllegalArgumentException")
        void withdrawNegativeAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(-10.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("transfer")
    class TransferTests {

        BankAccount account_Bob = new BankAccount("Bob", 100.0);

        @Test
        @DisplayName("happy path: exact balance after transfer")
        void transferHappyPath() {
            account.transfer(account_Bob, 50.0);

            assertEquals(50.0, account.getBalance());
            assertEquals(150.0, account_Bob.getBalance());
        }

        @Test
        @DisplayName("null target: throws IllegalArgumentException")
        void transferNullTarget() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.transfer(null, 50.0)
            );
            assertEquals("target cannot be null", ex.getMessage());
        }

        @Test
        @DisplayName("transfer to self: throws IllegalArgumentException")
        void transferSelf() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.transfer(account, 50.0)
            );
            assertEquals("cannot transfer to self", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("applyMonthlyInterest")
    class InterestTests {

        @Test
        @DisplayName("happy path: exact balance after depositing monthly interest")
        void interestHappyPath() {
            account.applyMonthlyInterest(12.0);

            assertEquals(101.0, account.getBalance());
        }

        @Test
        @DisplayName("zero balance: balance should remain the same")
        void interestZeroBalance() {
            account.withdraw(100.0);
            account.applyMonthlyInterest(12.0);

            assertEquals(0.0, account.getBalance());
        }

        @Test
        @DisplayName("zero interest rate: balance should remain the same")
        void interestZeroRate() {
            account.applyMonthlyInterest(0.0);

            assertEquals(100.0, account.getBalance());
        }

        @Test
        @DisplayName("negative interest rate: throws IllegalArgumentException")
        void interestNegativeRate() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.applyMonthlyInterest(-12.0)
            );
            assertEquals("rate cannot be negative", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("freeze")
    class FreezeTests {

        @Test
        @DisplayName("check not frozen")
        void not_frozen() {
            assertEquals(false, account.isFrozen());
        }

        @Test
        @DisplayName("check frozen, then unfreezed")
        void freeze_unfreeze() {
            account.freeze();
            assertEquals(true, account.isFrozen());
            account.unfreeze();
            assertEquals(false, account.isFrozen());
        }

    }
}
