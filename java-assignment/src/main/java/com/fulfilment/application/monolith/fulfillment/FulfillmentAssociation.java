package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "fulfillment_association", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"store_id", "product_id", "warehouse_id"})
})
public class FulfillmentAssociation extends io.quarkus.hibernate.orm.panache.PanacheEntity {
    
    @ManyToOne
    public Store store;

    @ManyToOne
    public Product product;

    @ManyToOne
    public DbWarehouse warehouse;
}