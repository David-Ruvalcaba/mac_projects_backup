package com.suppliestracker.backend.repository;

import com.suppliestracker.backend.model.SupplyItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


import java.time.LocalDate;
import java.util.List;

public interface SupplyItemRepository extends JpaRepository<SupplyItem, Long>,
                                              JpaSpecificationExecutor<SupplyItem>{
//    List<SupplyItem> findByType(String type);
//    List<SupplyItem> findByExpirationDateBefore(LocalDate expirationDate);
}
