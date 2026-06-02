package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ArchiveWarehouseUseCaseTest {

    @Mock private WarehouseStore warehouseStore;
    private ArchiveWarehouseUseCase useCase;

    @BeforeEach
    public void setUp() {
        useCase = new ArchiveWarehouseUseCase(warehouseStore);
    }

    @Test
    public void testArchiveWarehouse_Success() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-001";
        warehouse.archivedAt = null;

        assertDoesNotThrow(() -> useCase.archive(warehouse));
        assertNotNull(warehouse.archivedAt);
        verify(warehouseStore, times(1)).update(warehouse);
    }

    @Test
    public void testArchiveWarehouse_AlreadyArchived() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-001";
        warehouse.archivedAt = LocalDateTime.now();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> useCase.archive(warehouse));
        assertEquals("Warehouse is already archived", ex.getMessage());
        verify(warehouseStore, never()).update(warehouse);
    }
}