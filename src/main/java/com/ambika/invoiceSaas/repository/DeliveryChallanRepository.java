package com.ambika.invoiceSaas.repository;

import com.ambika.invoiceSaas.entity.DeliveryChallan;
import com.ambika.invoiceSaas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryChallanRepository extends JpaRepository<DeliveryChallan, Long> {
    List<DeliveryChallan> findByUserOrderByChallanDateDesc(User user);
    Optional<DeliveryChallan> findByIdAndUser(Long id, User user);
    long countByUser(User user);
}
