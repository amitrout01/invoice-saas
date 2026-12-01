package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.Customer;
import com.ambika.invoiceSaas.entity.Invoice;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByUser(User user);
    Optional<Invoice> findByIdAndUser(Long id, User user);
    Optional<Invoice> findByInvoiceNumberAndUser(String invoiceNumber, User user);
    boolean existsByInvoiceNumberAndUser(String invoiceNumber, User user);
    List<Invoice> findByCustomerAndUser(Customer customer, User user);
    List<Invoice> findByCustomer(Customer customer);
    long countByUser(User user);
}
