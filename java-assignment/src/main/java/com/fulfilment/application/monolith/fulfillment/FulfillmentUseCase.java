package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class FulfillmentUseCase {

    private final FulfillmentRepository repository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    @Inject
    EntityManager em;

    @Inject
    public FulfillmentUseCase(FulfillmentRepository repository,
                              ProductRepository productRepository,
                              WarehouseRepository warehouseRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Transactional
    public void associate(Long storeId, Long productId, Long warehouseId) {
        Store store = Store.findById(storeId);
        Product product = productRepository.findById(productId);
        DbWarehouse warehouse = warehouseRepository.findById(warehouseId);

        if (store == null || product == null || warehouse == null) {
            throw new IllegalArgumentException("Store, Product, or Warehouse not found");
        }

        // Prevent duplicate associations gracefully
        long existingAssociationCount = repository.count("store.id = ?1 and product.id = ?2 and warehouse.id = ?3", storeId, productId, warehouseId);
        if (existingAssociationCount > 0) {
            throw new IllegalArgumentException("This fulfillment association already exists");
        }

        // Constraint 1: Max 2 different Warehouses per Product per Store
        long productWarehouseCount = repository.count("store.id = ?1 and product.id = ?2", storeId, productId);
        if (productWarehouseCount >= 2) {
            throw new IllegalArgumentException("A Product can be fulfilled by a maximum of 2 different Warehouses per Store");
        }

        // Constraint 2: Max 3 different Warehouses total per Store
        Long distinctWarehousesForStore = em.createQuery(
                        "SELECT COUNT(DISTINCT f.warehouse.id) FROM FulfillmentAssociation f WHERE f.store.id = :storeId", Long.class)
                .setParameter("storeId", storeId)
                .getSingleResult();

        if (distinctWarehousesForStore != null && distinctWarehousesForStore >= 3) {
            throw new IllegalArgumentException("A Store can be fulfilled by a maximum of 3 different Warehouses");
        }

        // Constraint 3: Max 5 types of Products per Warehouse
        Long distinctProductsForWarehouse = em.createQuery(
                        "SELECT COUNT(DISTINCT f.product.id) FROM FulfillmentAssociation f WHERE f.warehouse.id = :warehouseId", Long.class)
                .setParameter("warehouseId", warehouseId)
                .getSingleResult();

        if (distinctProductsForWarehouse != null && distinctProductsForWarehouse >= 5) {
            throw new IllegalArgumentException("A Warehouse can store a maximum of 5 types of Products");
        }

        FulfillmentAssociation association = new FulfillmentAssociation();
        association.store = store;
        association.product = product;
        association.warehouse = warehouse;
        repository.persist(association);
    }
}