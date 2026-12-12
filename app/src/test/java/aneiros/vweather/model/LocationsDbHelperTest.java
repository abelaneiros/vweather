package aneiros.vweather.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LocationsDbHelperTest {

    private static Location location(int orderId, boolean enabled, boolean addressFound, double latitude, double longitude) {
        return new Location(orderId + 1L, orderId, null, "en", longitude, latitude, 0f, null, 0L, addressFound, enabled, null);
    }

    @Test
    public void nullLocationIsNotValid() {
        assertFalse(LocationsDbHelper.isLocationValid(null));
    }

    @Test
    public void disabledAutoLocationIsNotValid() {
        assertFalse(LocationsDbHelper.isLocationValid(location(0, false, true, 37.38, -5.99)));
    }

    @Test
    public void enabledAutoLocationIsValid() {
        assertTrue(LocationsDbHelper.isLocationValid(location(0, true, true, 37.38, -5.99)));
    }

    @Test
    public void fixedLocationIsValidEvenWhenEnabledFlagIsNotSet() {
        assertTrue(LocationsDbHelper.isLocationValid(location(1, false, true, 37.38, -5.99)));
    }

    @Test
    public void locationWithoutAddressAndCoordinatesIsNotValid() {
        assertFalse(LocationsDbHelper.isLocationValid(location(1, false, false, 0.0, 0.0)));
    }
}
