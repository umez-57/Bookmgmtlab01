package com.example.bookmanagement.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class StockUpdateDTO {

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    // Default constructor
    public StockUpdateDTO() {}

    // Constructor with parameter
    public StockUpdateDTO(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    // Getter and Setter
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    @Override
    public String toString() {
        return "StockUpdateDTO{" +
                "stockQuantity=" + stockQuantity +
                '}';
    }
}
