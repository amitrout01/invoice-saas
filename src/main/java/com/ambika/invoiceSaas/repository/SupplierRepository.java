package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.Supplier;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByUser(User user);
    Optional<Supplier> findByIdAndUser(Long id, User user);
    Optional<Supplier> findByMobileAndUser(String mobile, User user);
    long countByUser(User user);
}
