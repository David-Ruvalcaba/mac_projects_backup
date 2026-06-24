package com.suppliestracker.backend.controller;

import com.suppliestracker.backend.dto.SupplyItemFilter;
import com.suppliestracker.backend.model.SupplyItem;
import com.suppliestracker.backend.service.SupplyItemFilterService;
import com.suppliestracker.backend.repository.SupplyItemRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/supplies")
@CrossOrigin(origins = "*")
public class SupplyItemController {

    private final SupplyItemRepository supplyRepo;
    private final SupplyItemFilterService filterService;

    public SupplyItemController(SupplyItemRepository repo, SupplyItemFilterService filterService) {
        this.supplyRepo = repo;
        this.filterService = filterService;
    }

    @GetMapping
    public List<SupplyItem> getSupplies(@Valid SupplyItemFilter filter){
        return filterService.filterSupplies(filter);
    }

//    Keeping this to remember that this was the basic general way to get everything
//    @GetMapping
//    public List<SupplyItem> getSupplies(){
//        return supplyRepo.findAll();
//    }

    @PostMapping
    public SupplyItem createSupply(@RequestBody SupplyItem item){
        return supplyRepo.save(item);
    }

    @DeleteMapping("/{id}")
    public void deleteSupply(@PathVariable Long id){
        supplyRepo.deleteById(id);
    }


//    Keeping these as an example of path params
//    @GetMapping("/type/{type}")
//    public List<SupplyItem> getByType(@PathVariable String type){
//        return supplyRepo.findByType(type);
//    }

//    @GetMapping("/expiring-before/{date}")
//    public List<SupplyItem> getExpireBefore(@PathVariable String date){
//        LocalDate parsedDate = LocalDate.parse(date); //Format: yyyy-mm-dd
//        return supplyRepo.findByExpirationDateBefore(parsedDate);
//    }
}
