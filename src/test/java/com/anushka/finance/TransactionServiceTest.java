package com.anushka.finance;

import com.anushka.finance.dto.TransactionRequest;
import com.anushka.finance.dto.TransactionResponse;
import com.anushka.finance.exception.ResourceNotFoundException;
import com.anushka.finance.model.Transaction;
import com.anushka.finance.model.TransactionType;
import com.anushka.finance.model.User;
import com.anushka.finance.repository.TransactionRepository;
import com.anushka.finance.repository.UserRepository;
import com.anushka.finance.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private TransactionService transactionService;

    private User user;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L).name("Anushka").email("anushka@test.com").password("encoded").build();

        transaction = Transaction.builder()
                .id(1L).type(TransactionType.EXPENSE).category("Food")
                .amount(new BigDecimal("500.00")).date(LocalDate.now()).user(user).build();
    }

    @Test
    void create_shouldSaveAndReturnTransaction() {
        TransactionRequest req = new TransactionRequest();
        req.setType(TransactionType.EXPENSE);
        req.setCategory("Food");
        req.setAmount(new BigDecimal("500.00"));
        req.setDate(LocalDate.now());

        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        TransactionResponse response = transactionService.create("anushka@test.com", req);

        assertThat(response.getCategory()).isEqualTo("Food");
        assertThat(response.getAmount()).isEqualByComparingTo("500.00");
        assertThat(response.getType()).isEqualTo(TransactionType.EXPENSE);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void getById_shouldThrowWhenNotFound() {
        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getById("anushka@test.com", 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void delete_shouldRemoveTransaction() {
        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        transactionService.delete("anushka@test.com", 1L);

        verify(transactionRepository).delete(transaction);
    }

    @Test
    void update_shouldModifyAndReturnTransaction() {
        TransactionRequest req = new TransactionRequest();
        req.setType(TransactionType.EXPENSE);
        req.setCategory("Transport");
        req.setAmount(new BigDecimal("200.00"));
        req.setDate(LocalDate.now());

        Transaction updated = Transaction.builder()
                .id(1L).type(TransactionType.EXPENSE).category("Transport")
                .amount(new BigDecimal("200.00")).date(LocalDate.now()).user(user).build();

        when(userRepository.findByEmail("anushka@test.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any())).thenReturn(updated);

        TransactionResponse response = transactionService.update("anushka@test.com", 1L, req);

        assertThat(response.getCategory()).isEqualTo("Transport");
        assertThat(response.getAmount()).isEqualByComparingTo("200.00");
    }
}
