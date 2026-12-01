package com.finance;

import com.finance.dto.AccountDto;
import com.finance.dto.CategoryBudgetDto;
import com.finance.dto.TransactionDto;
import com.finance.model.Account;
import com.finance.model.CategoryBudget;
import com.finance.model.Transaction;
import com.finance.model.UserReportConfig;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

import java.time.LocalDate;

@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
})
public class Main implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        Transaction transaction = Transaction.builder()
                .title("Zakupy spożywcze")
                .amount(215.50)
                .category("Jedzenie")
                .date(LocalDate.now())
                .build();

        Account account = Account.builder()
                .accountNumber("PL1234567890")
                .ownerName("Jan Kowalski")
                .balance(5000.0)
                .currency("PLN")
                .build();

        CategoryBudget budget = new CategoryBudget(1L, "Jedzenie", 800.0, 300.0);

        UserReportConfig config = UserReportConfig.builder()
                .reportTitle("Raport testowy")
                .startDate(LocalDate.of(2026, 3, 1))
                .endDate(LocalDate.of(2026, 3, 31))
                .includeCategories(true)
                .exportFormat("PDF")
                .build();

        System.out.println("Transaction: " + transaction);
        System.out.println("Account: " + account);
        System.out.println("CategoryBudget: " + budget);
        System.out.println("UserReportConfig: " + config);

        // Szybki test rollbacku DTO
        TransactionDto txSnapshot = TransactionDto.fromEntity(transaction);
        transaction.setAmount(9999.0);
        txSnapshot.restoreToEntity(transaction);
        System.out.println("Transaction po rollbacku: " + transaction);

        AccountDto accSnapshot = AccountDto.fromEntity(account);
        account.setBalance(0.0);
        accSnapshot.restoreToEntity(account);
        System.out.println("Account po rollbacku: " + account);

        CategoryBudgetDto budgetSnapshot = CategoryBudgetDto.fromEntity(budget);
        budget.setCurrentSpent(777.0);
        budgetSnapshot.restoreToEntity(budget);
        System.out.println("CategoryBudget po rollbacku: " + budget);

        System.out.println("Aplikacja działa na http://localhost:4000");
    }
}