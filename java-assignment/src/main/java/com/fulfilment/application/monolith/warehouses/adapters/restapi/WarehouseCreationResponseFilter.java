package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class WarehouseCreationResponseFilter implements ContainerResponseFilter {
    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        if ("POST".equalsIgnoreCase(requestContext.getMethod()) && 
            requestContext.getUriInfo().getPath().equals("warehouse")) {
            if (responseContext.getStatus() == 200) {
                responseContext.setStatus(201);
            }
        }
    }
}