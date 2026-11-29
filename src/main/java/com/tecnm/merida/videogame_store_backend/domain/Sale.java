package com.tecnm.merida.videogame_store_backend.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

public class Sale {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Integer saleId;

    @NotNull(message = "Client ID is required")
    @Positive(message = "Client ID must be positive")
    private Integer clientId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Integer userId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime date;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal total;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean active = true;

    @Valid
    @NotEmpty(message = "A sale must contain at least one product")
    private List<@NotNull SaleItem> items = new ArrayList<>();

    public Integer getSaleId() {
        return saleId;
    }

    public void setSaleId(Integer saleId) {
        this.saleId = saleId;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }
}
