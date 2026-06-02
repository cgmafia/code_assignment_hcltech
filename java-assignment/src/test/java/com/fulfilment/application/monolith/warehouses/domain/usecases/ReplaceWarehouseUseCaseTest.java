package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReplaceWarehouseUseCaseTest {

    @Mock private WarehouseStore warehouseStore;
    private ReplaceWarehouseUseCase useCase;

    @BeforeEach
    public void setUp() {
        useCase = new ReplaceWarehouseUseCase(warehouseStore);
    }

    @Test
    public void testReplaceWarehouse_Success() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU-001";
        oldWarehouse.stock = 50;
        oldWarehouse.archivedAt = null;

        when(warehouseStore.findByBusinessUnitCode("BU-001")).thenReturn(oldWarehouse);

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "BU-001";
        newWarehouse.capacity = 100;
        newWarehouse.stock = 50;

        assertDoesNotThrow(() -> useCase.replace(newWarehouse));
        assertNotNull(oldWarehouse.archivedAt);
        verify(warehouseStore, times(1)).update(oldWarehouse);
        verify(warehouseStore, times(1)).create(newWarehouse);
    }

    @Test
    public void testReplaceWarehouse_ActiveWarehouseNotFound() {
        when(warehouseStore.findByBusinessUnitCode("BU-001")).thenReturn(null);
        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "BU-001";

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> useCase.replace(newWarehouse));
        assertEquals("Active warehouse not found for replacement", ex.getMessage());
    }

    @Test
    public void testReplaceWarehouse_StockMismatch() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU-001";
        oldWarehouse.stock = 50;
        when(warehouseStore.findByBusinessUnitCode("BU-001")).thenReturn(oldWarehouse);

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "BU-001";
        newWarehouse.capacity = 100;
        newWarehouse.stock = 40; // Mismatch

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> useCase.replace(newWarehouse));
        assertEquals("New warehouse stock must match the previous warehouse stock", ex.getMessage());
    }
}