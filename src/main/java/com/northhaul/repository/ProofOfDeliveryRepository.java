package com.northhaul.repository;

import com.northhaul.entity.ProofOfDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProofOfDeliveryRepository extends JpaRepository<ProofOfDelivery, Long> {
    List<ProofOfDelivery> findByShipmentId(Long shipmentId);
}
