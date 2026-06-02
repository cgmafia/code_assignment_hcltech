package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional; // <-- ADDED

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {
    private final WarehouseStore warehouseStore;
    private final LocationResolver locationResolver;

    public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
        this.warehouseStore = warehouseStore;
        this.locationResolver = locationResolver;
    }

    @Override
    @Transactional // <-- ADDED
    public void create(Warehouse warehouse) {
        Location loc = locationResolver.resolveByIdentifier(warehouse.location);
        if (loc == null) {
            throw new IllegalArgumentException("Invalid location identifier");
        }

        if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
            throw new IllegalArgumentException("Business Unit Code already exists");
        }

        long activeCount = warehouseStore.getAll().stream()
                .filter(w -> w.location.equals(warehouse.location) && w.archivedAt == null)
                .count();
        if (activeCount >= loc.maxNumberOfWarehouses) {
            throw new IllegalArgumentException("Maximum number of warehouses reached for this location");
        }

        int currentCapacity = warehouseStore.getAll().stream()
                .filter(w -> w.location.equals(warehouse.location) && w.archivedAt == null)
                .mapToInt(w -> w.capacity != null ? w.capacity : 0)
                .sum();
        if (currentCapacity + warehouse.capacity > loc.maxCapacity) {
            throw new IllegalArgumentException("Location maximum capacity exceeded");
        }

        if (warehouse.stock != null && warehouse.capacity != null && warehouse.stock > warehouse.capacity) {
            throw new IllegalArgumentException("Stock cannot exceed warehouse capacity");
        }

        warehouseStore.create(warehouse);
    }
}