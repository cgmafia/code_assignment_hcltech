package com.fulfilment.application.monolith.fulfillment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;

@Path("/fulfillment")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class FulfillmentResource {

    @Inject
    FulfillmentUseCase fulfillmentUseCase;

    @POST
    @Path("/associate")
    // Removed @Transactional here, it's handled by the UseCase
    public Response associate(@QueryParam("storeId") Long storeId,
                              @QueryParam("productId") Long productId,
                              @QueryParam("warehouseId") Long warehouseId) {
        try {
            fulfillmentUseCase.associate(storeId, productId, warehouseId);
            return Response.status(Response.Status.CREATED).entity("Association created successfully").build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}