package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.Quotation;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends JpaRepository<Quotation, Long> {
    List<Quotation> findByUserOrderByQuotationDateDesc(User user);
    
    @Query("SELECT q FROM Quotation q LEFT JOIN FETCH q.customer LEFT JOIN FETCH q.items qi LEFT JOIN FETCH qi.product WHERE q.id = :id AND q.user = :user")
    Optional<Quotation> findByIdAndUserWithItems(@Param("id") Long id, @Param("user") User user);

    Optional<Quotation> findByIdAndUser(Long id, User user);
    long countByUser(User user);
}
