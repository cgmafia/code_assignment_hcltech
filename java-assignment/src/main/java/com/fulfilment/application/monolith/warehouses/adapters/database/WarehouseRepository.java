package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

    @Override
    public List<Warehouse> getAll() {
        // FIX: Only return active (non-archived) warehouses
        return list("archivedAt is null").stream().map(DbWarehouse::toWarehouse).toList();
    }

    @Override
    public void create(Warehouse warehouse) {
        DbWarehouse db = new DbWarehouse();
        mapToDb(db, warehouse);
        db.createdAt = LocalDateTime.now();
        persist(db);
    }

    @Override
    public void update(Warehouse warehouse) {
        // FIX: Ensure we find the active one, or the specific one being updated
        DbWarehouse existing = find("businessUnitCode = ?1", warehouse.businessUnitCode).firstResult();
        if (existing != null) {
            mapToDb(existing, warehouse);
            persist(existing);
        }
    }

    @Override
    public void remove(Warehouse warehouse) {
        delete("businessUnitCode", warehouse.businessUnitCode);
    }

    @Override
    public Warehouse findByBusinessUnitCode(String buCode) {
        // FIX: Only return active (non-archived) warehouses
        DbWarehouse db = find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
        return db != null ? db.toWarehouse() : null;
    }

    private void mapToDb(DbWarehouse db, Warehouse w) {
        db.businessUnitCode = w.businessUnitCode;
        db.location = w.location;
        db.capacity = w.capacity;
        db.stock = w.stock;
        db.archivedAt = w.archivedAt;
        if (w.createdAt != null && db.createdAt == null) {
            db.createdAt = w.createdAt;
        }
    }
}