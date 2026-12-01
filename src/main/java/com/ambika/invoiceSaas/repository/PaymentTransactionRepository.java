package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.Customer;
import com.ambika.invoiceSaas.entity.PaymentTransaction;
import com.ambika.invoiceSaas.entity.Supplier;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findByUser(User user);
    List<PaymentTransaction> findByUserOrderByPaymentDateDesc(User user);
    List<PaymentTransaction> findByUserAndTypeOrderByPaymentDateDesc(User user, String type);
    List<PaymentTransaction> findByCustomerAndUser(Customer customer, User user);
    List<PaymentTransaction> findBySupplierAndUser(Supplier supplier, User user);
    long countByUser(User user);
}
