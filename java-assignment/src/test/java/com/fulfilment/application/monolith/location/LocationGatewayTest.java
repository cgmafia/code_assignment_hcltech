package com.fulfilment.application.monolith.location;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LocationGatewayTest {

    @Test
    public void testWhenResolveExistingLocationShouldReturn() {
        LocationGateway locationGateway = new LocationGateway();
        Location location = locationGateway.resolveByIdentifier("ZWOLLE-001");
        
        assertNotNull(location);
        assertEquals("ZWOLLE-001", location.identification);
        assertEquals(1, location.maxNumberOfWarehouses);
        assertEquals(40, location.maxCapacity);
    }

    @Test
    public void testWhenResolveNonExistingLocationShouldReturnNull() {
        LocationGateway locationGateway = new LocationGateway();
        Location location = locationGateway.resolveByIdentifier("NON-EXISTENT-LOC");
        assertNull(location);
    }
}