package com.finance;

import com.finance.controller.AccountController;
import com.finance.controller.TransactionController;
import com.finance.dto.AccountDto;
import com.finance.dto.CategoryBudgetDto;
import com.finance.dto.TransactionDto;
import com.finance.model.Account;
import com.finance.model.CategoryBudget;
import com.finance.model.Transaction;
import com.finance.model.UserReportConfig;
import com.finance.service.AccountService;
import com.finance.service.FinanceManager;
import com.finance.service.TransactionService;
import com.finance.service.XmlManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        JpaRepositoriesAutoConfiguration.class
})
@ComponentScan(
        basePackages = "com.finance",
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {
                        AccountController.class,
                        TransactionController.class,
                        AccountService.class,
                        TransactionService.class
                }
        )
)
public class Main implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        runLab2Streams();
        runLab3Xml();
        runLab4Lombok();
        System.out.println("\nAplikacja działa na http://localhost:4000");
    }

    public void runLab2Streams() {
        System.out.println("LAB 2: strumienie i pliki");
        FinanceManager manager = new FinanceManager();
        manager.addSampleData();

        System.out.println("Transakcje z kategorii 'Jedzenie'");
        manager.filterByCategory("Jedzenie").forEach(System.out::println);

        System.out.println("\nLiczba wystąpień kategorii");
        Map<String, Long> occurrences = manager.countCategoryOccurrences();
        occurrences.forEach((cat, count) -> System.out.println(cat + ": " + count + " razy"));

        String dataFile = "transakcje.txt";
        manager.saveUsingJavaIo(dataFile);
        manager.readUsingJavaNio(dataFile);
    }

    public void runLab3Xml() throws IOException {
        System.out.println("\nLAB 3: XML");
        XmlManager xmlManager = new XmlManager();

        FinanceManager manager = new FinanceManager();
        manager.addSampleData();
        List<Transaction> transactions = manager.filterByCategory("Jedzenie");
        long nextId = 1;
        for (Transaction transaction : transactions) {
            transaction.setId(nextId++);
        }

        String xmlFile = "transakcje.xml";
        xmlManager.saveTransactionsToXml(transactions, xmlFile);

        System.out.println("\nZawartość pliku " + xmlFile);
        xmlManager.displayXml(xmlFile);

        System.out.println("\nObiekty odczytane z XML");
        List<Transaction> loadedFromXml = xmlManager.readTransactionsFromXml(xmlFile);
        loadedFromXml.forEach(System.out::println);

        String invalidFile = "transakcje_bledne.xml";
        try (FileWriter writer = new FileWriter(invalidFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<FinanceCatalogue>\n"
                    + "<Transaction id=\"1\"><Title>Poprawna</Title><Amount>10.0</Amount><Category>Test</Category><Date>2026-03-01</Date></Transaction>\n"
                    + "<Transaction id=\"2\"><Title></Title><Amount>20</Amount><Category>Test</Category><Date>2026-03-01</Date></Transaction>\n"
                    + "<Transaction id=\"3\"><Title>Zla kwota</Title><Amount>abc</Amount><Category>Test</Category><Date>2026-03-01</Date></Transaction>\n"
                    + "<Transaction id=\"4\"><Title>Zla data</Title><Amount>5</Amount><Category>Test</Category><Date>01-03-2026</Date></Transaction>\n"
                    + "<Transaction id=\"5\"><Title>Brak kategorii</Title><Amount>5</Amount><Date>2026-03-01</Date></Transaction>\n"
                    + "</FinanceCatalogue>");
        }
        System.out.println("\nOdczyt pliku z błędnymi danymi");
        List<Transaction> valid = xmlManager.readTransactionsFromXml(invalidFile);
        System.out.println("Utworzono " + valid.size() + " obiektów");
        valid.forEach(System.out::println);
    }

    public void runLab4Lombok() {
        System.out.println("\nLAB 4: Lombok & Builder");
        Transaction transaction = Transaction.builder()
                .title("Zakupy spożywcze")
                .amount(215.50)
                .category("Jedzenie")
                .date(LocalDate.now())
                .build();
        System.out.println("Builder Transaction: " + transaction);

        Account account = Account.builder()
                .accountNumber("PL1213767890")
                .ownerName("Karol Nawrocki")
                .balance(5000.0)
                .currency("PLN")
                .build();
        System.out.println("Builder Account: " + account);

        UserReportConfig reportConfig = UserReportConfig.builder()
                .reportTitle("Miesięczny Raport Wydatków")
                .startDate(LocalDate.of(2026, 3, 1))
                .endDate(LocalDate.of(2026, 3, 31))
                .includeCategories(true)
                .exportFormat("PDF")
                .build();
        System.out.println("Builder ReportConfig: " + reportConfig);

        dtoRollbackDemo();
    }

    private void dtoRollbackDemo() {
        System.out.println("\nDTO, rollback");

        Transaction tx = new Transaction("Paliwo", 250.0, "Transport", LocalDate.of(2026, 3, 2));
        tx.setId(1L);
        TransactionDto txSnapshot = TransactionDto.fromEntity(tx);
        System.out.println("Migawka DTO:   " + txSnapshot);

        tx.setAmount(999.0);
        tx.setCategory("Test");
        System.out.println("Po zmianach:   " + tx);

        txSnapshot.restoreToEntity(tx);
        System.out.println("Po rollbacku:  " + tx);

        Account acc = new Account(1L, "PL111", "Karol Nawrocki", 5000.0, "PLN", true);
        AccountDto accSnapshot = AccountDto.fromEntity(acc);
        acc.setBalance(0.0);
        acc.setActive(false);
        System.out.println("\nKonto po zmianach:  " + acc);
        accSnapshot.restoreToEntity(acc);
        System.out.println("Konto po rollbacku: " + acc);

        CategoryBudget cb = new CategoryBudget(1L, "Jedzenie", 800.0, 300.0);
        CategoryBudgetDto cbSnapshot = CategoryBudgetDto.fromEntity(cb);
        cb.setCurrentSpent(9999.0);
        System.out.println("\nBudżet po zmianie:  " + cb);
        cbSnapshot.restoreToEntity(cb);
        System.out.println("Budżet po rollbacku: " + cb);
    }
}