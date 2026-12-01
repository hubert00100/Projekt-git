package com.finance.controller;

import com.finance.model.Transaction;
import com.finance.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    private TransactionController controller;

    @BeforeEach
    void setUp() {
        controller = new TransactionController(transactionService);
    }

    // Zwraca listę aktywnych transakcji, gdy nie podano kategorii
    @Test
    void shouldReturnAllActiveTransactionsWhenNoCategoryProvided() {
        Transaction tx = Transaction.builder()
                .id(1L)
                .title("Zakupy")
                .amount(150.0)
                .category("Jedzenie")
                .date(LocalDate.of(2026, 12, 1))
                .active(true)
                .build();

        when(transactionService.getTransactions(false)).thenReturn(List.of(tx));

        List<Transaction> result = controller.getAll(false, null);

        assertEquals(1, result.size());
        assertEquals("Zakupy", result.get(0).getTitle());
        verify(transactionService).getTransactions(false);
        verifyNoMoreInteractions(transactionService);
    }

    // Filtruje transakcje po podanej kategorii
    @Test
    void shouldFilterByCategoryWhenCategoryIsPresent() {
        Transaction tx = Transaction.builder()
                .id(2L)
                .title("Bilet")
                .amount(12.0)
                .category("Transport")
                .date(LocalDate.of(2026, 12, 1))
                .active(true)
                .build();

        when(transactionService.getTransactionsByCategory("Transport")).thenReturn(List.of(tx));

        List<Transaction> result = controller.getAll(false, "Transport");

        assertEquals(1, result.size());
        assertEquals("Transport", result.get(0).getCategory());
        verify(transactionService).getTransactionsByCategory("Transport");
        verifyNoMoreInteractions(transactionService);
    }

    // Zwraca 200 OK i transakcję, gdy rekord istnieje
    @Test
    void shouldReturnOkWhenTransactionExists() {
        Transaction tx = Transaction.builder()
                .id(5L)
                .title("Prąd")
                .amount(220.0)
                .category("Rachunki")
                .date(LocalDate.of(2026, 12, 1))
                .active(true)
                .build();

        when(transactionService.getTransaction(5L)).thenReturn(Optional.of(tx));

        ResponseEntity<Transaction> response = controller.getById(5L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(5L, response.getBody().getId());
    }

    // Zwraca 404 Not Found, gdy transakcja nie istnieje
    @Test
    void shouldReturnNotFoundWhenTransactionDoesNotExist() {
        when(transactionService.getTransaction(999L)).thenReturn(Optional.empty());

        ResponseEntity<Transaction> response = controller.getById(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Tworzy transakcję i zwraca status 201 Created
    @Test
    void shouldCreateTransactionWithCreatedStatus() {
        Transaction input = Transaction.builder()
                .title("Kawa")
                .amount(18.5)
                .category("Jedzenie")
                .date(LocalDate.of(2026, 12, 1))
                .active(true)
                .build();

        Transaction saved = Transaction.builder()
                .id(10L)
                .title("Kawa")
                .amount(18.5)
                .category("Jedzenie")
                .date(LocalDate.of(2026, 12, 1))
                .active(true)
                .build();

        when(transactionService.createTransaction(input)).thenReturn(saved);

        ResponseEntity<Transaction> response = controller.create(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
    }

    // Zwraca mapę z sumą aktywnych transakcji
    @Test
    void shouldReturnActiveAmountSumMap() {
        when(transactionService.getActiveAmountSum()).thenReturn(382.5);

        Map<String, Double> sumMap = controller.sumActive();

        assertTrue(sumMap.containsKey("activeAmountSum"));
        assertEquals(382.5, sumMap.get("activeAmountSum"));
        verify(transactionService).getActiveAmountSum();
    }

    // Trwale usuwa transakcję i zwraca 204 No Content
    @Test
    void shouldReturnNoContentWhenPermanentDeleteSucceeds() {
        when(transactionService.deleteTransaction(3L)).thenReturn(true);

        ResponseEntity<Void> deleteResponse = controller.hardDelete(3L);

        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());
        verify(transactionService).deleteTransaction(3L);
    }
}