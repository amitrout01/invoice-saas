package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.Product;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByUser(User user);
    Optional<Product> findByIdAndUser(Long id, User user);
    Optional<Product> findBySkuAndUser(String sku, User user);
    long countByUser(User user);
}
