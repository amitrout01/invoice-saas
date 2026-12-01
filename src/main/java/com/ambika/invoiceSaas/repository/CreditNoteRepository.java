package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.CreditNote;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CreditNoteRepository extends JpaRepository<CreditNote, Long> {
    List<CreditNote> findByUser(User user);
    Optional<CreditNote> findByIdAndUser(Long id, User user);
    List<CreditNote> findByInvoiceId(Long invoiceId);
    boolean existsByCreditNoteNumberAndUser(String creditNoteNumber, User user);
    long countByUser(User user);
}
