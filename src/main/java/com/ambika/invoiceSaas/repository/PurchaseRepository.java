package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.Purchase;
import com.ambika.invoiceSaas.entity.Supplier;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    List<Purchase> findByUser(User user);
    Optional<Purchase> findByIdAndUser(Long id, User user);
    List<Purchase> findBySupplierAndUser(Supplier supplier, User user);
    List<Purchase> findBySupplier(Supplier supplier);
    long countByUser(User user);
}
