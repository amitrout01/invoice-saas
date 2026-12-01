package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.Expense;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUser(User user);
    List<Expense> findByUserOrderByExpenseDateDesc(User user);
    Optional<Expense> findByIdAndUser(Long id, User user);
    long countByUser(User user);
}
