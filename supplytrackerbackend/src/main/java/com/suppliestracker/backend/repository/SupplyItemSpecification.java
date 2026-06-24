package com.suppliestracker.backend.repository;

import com.suppliestracker.backend.dto.SupplyItemFilter;
import com.suppliestracker.backend.model.SupplyItem;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class SupplyItemSpecification {

    public static Specification<SupplyItem> withFilters(SupplyItemFilter filter){
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(filter.getType() != null){
                predicates.add(cb.equal(root.get("type"), filter.getType()));
            }
            if(filter.getSubtype() != null){
                predicates.add(cb.equal(root.get("subtype"), filter.getSubtype()));
            }
            if(filter.getExpirationDate() != null){
                predicates.add(cb.lessThanOrEqualTo(root.get("expirationDate"), filter.getExpirationDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
