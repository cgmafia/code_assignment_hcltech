package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional; // <-- ADDED
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {
    private final WarehouseStore warehouseStore;

    public ReplaceWarehouseUseCase(WarehouseStore warehouseStore) {
        this.warehouseStore = warehouseStore;
    }

    @Override
    @Transactional // <-- ADDED
    public void replace(Warehouse newWarehouse) {
        Warehouse oldWarehouse = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
        if (oldWarehouse == null || oldWarehouse.archivedAt != null) {
            throw new IllegalArgumentException("Active warehouse not found for replacement");
        }

        if (newWarehouse.capacity == null || oldWarehouse.stock == null || newWarehouse.capacity < oldWarehouse.stock) {
            throw new IllegalArgumentException("New warehouse capacity cannot accommodate existing stock");
        }

        if (newWarehouse.stock == null || !newWarehouse.stock.equals(oldWarehouse.stock)) {
            throw new IllegalArgumentException("New warehouse stock must match the previous warehouse stock");
        }

        oldWarehouse.archivedAt = LocalDateTime.now();
        warehouseStore.update(oldWarehouse);

        newWarehouse.createdAt = LocalDateTime.now();
        warehouseStore.create(newWarehouse);
    }
}