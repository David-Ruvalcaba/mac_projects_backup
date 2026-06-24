package com.suppliestracker.backend.dto;

//validators
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class SupplyItemFilter {

    @Pattern(regexp = "^\\d+\\.\\d+%$", message = "Type must be in the format 'X.X%'")
    private String type;
    @Pattern(regexp = "^\\d+L(?:/\\d+L)?$", message = "SubType must be in the format 'XL' or 'XL/XL'")
    private String subtype;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expirationDate;

    public String getType() {
        return type;
    }
    public void setType(String type){
        this.type = type;
    }
    public String getSubtype(){
        return subtype;
    }
    public void setSubtype(String subtype){
        this.subtype = subtype;
    }
    public LocalDate getExpirationDate(){
        return expirationDate;
    }
    public void setExpirationDate(LocalDate expirationDate){
        this.expirationDate = expirationDate;
    }
}
