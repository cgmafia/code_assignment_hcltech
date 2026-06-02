package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateWarehouseUseCaseTest {

    @Mock private WarehouseStore warehouseStore;
    @Mock private LocationResolver locationResolver;
    private CreateWarehouseUseCase useCase;

    @BeforeEach
    public void setUp() {
        useCase = new CreateWarehouseUseCase(warehouseStore, locationResolver);
    }

    @Test
    public void testCreateWarehouse_Success() {
        when(locationResolver.resolveByIdentifier("LOC-001")).thenReturn(new Location("LOC-001", 2, 100));
        when(warehouseStore.findByBusinessUnitCode("BU-001")).thenReturn(null);
        when(warehouseStore.getAll()).thenReturn(Collections.emptyList());

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-001";
        warehouse.location = "LOC-001";
        warehouse.capacity = 50;
        warehouse.stock = 20;

        assertDoesNotThrow(() -> useCase.create(warehouse));
        verify(warehouseStore, times(1)).create(warehouse);
    }

    @Test
    public void testCreateWarehouse_InvalidLocation() {
        when(locationResolver.resolveByIdentifier("INVALID")).thenReturn(null);
        Warehouse warehouse = new Warehouse();
        warehouse.location = "INVALID";
        warehouse.businessUnitCode = "BU-001";

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse));
        assertEquals("Invalid location identifier", ex.getMessage());
    }

    @Test
    public void testCreateWarehouse_DuplicateBusinessUnitCode() {
        when(locationResolver.resolveByIdentifier("LOC-001")).thenReturn(new Location("LOC-001", 2, 100));
        when(warehouseStore.findByBusinessUnitCode("BU-001")).thenReturn(new Warehouse());

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-001";
        warehouse.location = "LOC-001";

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse));
        assertEquals("Business Unit Code already exists", ex.getMessage());
    }

    @Test
    public void testCreateWarehouse_MaxCapacityExceeded() {
        when(locationResolver.resolveByIdentifier("LOC-001")).thenReturn(new Location("LOC-001", 2, 100));
        when(warehouseStore.findByBusinessUnitCode("BU-001")).thenReturn(null);
        
        Warehouse existing = new Warehouse();
        existing.location = "LOC-001";
        existing.capacity = 80;
        existing.archivedAt = null;
        when(warehouseStore.getAll()).thenReturn(List.of(existing));

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-001";
        warehouse.location = "LOC-001";
        warehouse.capacity = 30; // 80 + 30 > 100
        warehouse.stock = 10;

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse));
        assertEquals("Location maximum capacity exceeded", ex.getMessage());
    }
}