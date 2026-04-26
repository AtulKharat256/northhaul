package com.northhaul.repository;

import com.northhaul.entity.StatusEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StatusEventRepository extends JpaRepository<StatusEvent, Long> {
    List<StatusEvent> findByShipmentIdOrderByTimestampAsc(Long shipmentId);
}
