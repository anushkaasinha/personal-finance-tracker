package com.anushka.finance.service;

import com.anushka.finance.dto.TransactionRequest;
import com.anushka.finance.dto.TransactionResponse;
import com.anushka.finance.exception.ResourceNotFoundException;
import com.anushka.finance.model.Transaction;
import com.anushka.finance.model.TransactionType;
import com.anushka.finance.model.User;
import com.anushka.finance.repository.TransactionRepository;
import com.anushka.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public TransactionResponse create(String email, TransactionRequest request) {
        User user = getUser(email);
        Transaction tx = Transaction.builder()
                .type(request.getType())
                .category(request.getCategory())
                .amount(request.getAmount())
                .description(request.getDescription())
                .date(request.getDate())
                .user(user)
                .build();
        return toResponse(transactionRepository.save(tx));
    }

    public Page<TransactionResponse> getAll(String email, int page, int size,
                                            String type, String category) {
        User user = getUser(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

        if (type != null) {
            return transactionRepository
                    .findByUserIdAndType(user.getId(), TransactionType.valueOf(type.toUpperCase()), pageable)
                    .map(this::toResponse);
        }
        if (category != null) {
            return transactionRepository
                    .findByUserIdAndCategory(user.getId(), category, pageable)
                    .map(this::toResponse);
        }
        return transactionRepository.findByUserId(user.getId(), pageable).map(this::toResponse);
    }

    public TransactionResponse getById(String email, Long id) {
        Transaction tx = getTransaction(email, id);
        return toResponse(tx);
    }

    @Transactional
    public TransactionResponse update(String email, Long id, TransactionRequest request) {
        Transaction tx = getTransaction(email, id);
        tx.setType(request.getType());
        tx.setCategory(request.getCategory());
        tx.setAmount(request.getAmount());
        tx.setDescription(request.getDescription());
        tx.setDate(request.getDate());
        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public void delete(String email, Long id) {
        Transaction tx = getTransaction(email, id);
        transactionRepository.delete(tx);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Transaction getTransaction(String email, Long id) {
        User user = getUser(email);
        Transaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
        if (!tx.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Transaction not found: " + id);
        }
        return tx;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private TransactionResponse toResponse(Transaction tx) {
        TransactionResponse r = new TransactionResponse();
        r.setId(tx.getId());
        r.setType(tx.getType());
        r.setCategory(tx.getCategory());
        r.setAmount(tx.getAmount());
        r.setDescription(tx.getDescription());
        r.setDate(tx.getDate());
        return r;
    }
}
