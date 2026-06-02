package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ArchiveWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.CreateWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ReplaceWarehouseUseCase;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response; // <-- ADDED
import java.util.List;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

    @Inject private WarehouseRepository warehouseRepository;
    @Inject private CreateWarehouseUseCase createUseCase;
    @Inject private ReplaceWarehouseUseCase replaceUseCase;
    @Inject private ArchiveWarehouseUseCase archiveUseCase;

    @Override
    public List<Warehouse> listAllWarehousesUnits() {
        return warehouseRepository.getAll().stream()
                .map(this::toApiWarehouse)
                .toList();
    }

    // NOTE: If the generated interface forces 'Warehouse' return type, change this back to 'Warehouse' 
    // and rely on Quarkus OpenAPI generator's automatic 201 mapping, or modify the YAML to allow Response.
    @Override
    public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
        try {
            com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain = toDomain(data);
            createUseCase.create(domain);
            return toApiWarehouse(domain); // <-- REVERTED: Returns Warehouse, not Response
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    @Override
    public Warehouse getAWarehouseUnitByID(String id) {
        com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain = warehouseRepository.findByBusinessUnitCode(id);
        if (domain == null || domain.archivedAt != null) {
            throw new WebApplicationException("Warehouse not found", 404);
        }
        return toApiWarehouse(domain);
    }

    @Override
    public void archiveAWarehouseUnitByID(String id) {
        com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain = warehouseRepository.findByBusinessUnitCode(id);
        if (domain == null) {
            throw new WebApplicationException("Warehouse not found", 404);
        }
        archiveUseCase.archive(domain);
    }

    @Override
    public Warehouse replaceTheCurrentActiveWarehouse(String businessUnitCode, @NotNull Warehouse data) {
        try {
            data.setBusinessUnitCode(businessUnitCode);
            com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain = toDomain(data);
            replaceUseCase.replace(domain);
            return toApiWarehouse(domain);
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }
    }

    private Warehouse toApiWarehouse(com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain) {
        var api = new Warehouse();
        api.setBusinessUnitCode(domain.businessUnitCode);
        api.setLocation(domain.location);
        api.setCapacity(domain.capacity);
        api.setStock(domain.stock);
        return api;
    }

    private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(Warehouse api) {
        var domain = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
        domain.businessUnitCode = api.getBusinessUnitCode();
        domain.location = api.getLocation();
        domain.capacity = api.getCapacity();
        domain.stock = api.getStock();
        return domain;
    }
}