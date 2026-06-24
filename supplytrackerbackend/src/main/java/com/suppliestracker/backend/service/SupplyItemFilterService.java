package com.suppliestracker.backend.service;

import com.suppliestracker.backend.model.SupplyItem;
import com.suppliestracker.backend.dto.SupplyItemFilter;
import com.suppliestracker.backend.repository.SupplyItemRepository;
import com.suppliestracker.backend.repository.SupplyItemSpecification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SupplyItemFilterService {

    private final SupplyItemRepository repo;

    public SupplyItemFilterService(SupplyItemRepository repo){
        this.repo = repo;
    }

    public List<SupplyItem> filterSupplies(SupplyItemFilter filter){
        return repo.findAll(SupplyItemSpecification.withFilters(filter));
        // no filter
//        return repo.findAll();
    }
}
