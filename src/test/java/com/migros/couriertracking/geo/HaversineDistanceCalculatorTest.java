package com.migros.couriertracking.geo;

import com.migros.couriertracking.domain.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HaversineDistanceCalculatorTest {

    private final DistanceCalculator calculator = new HaversineDistanceCalculator();

    @Test
    void distanceToSamePointIsZero() {
        GeoPoint p = new GeoPoint(40.9923307, 29.1244229);
        assertThat(calculator.distanceMeters(p, p)).isCloseTo(0.0, org.assertj.core.data.Offset.offset(0.0001));
    }

    @Test
    void oneDegreeOfLongitudeAtEquatorIsAboutOneEleventhOfEarth() {
        // ~111.19 km per degree along the equator.
        double meters = calculator.distanceMeters(new GeoPoint(0, 0), new GeoPoint(0, 1));
        assertThat(meters).isCloseTo(111_195, org.assertj.core.data.Offset.offset(50.0));
    }

    @Test
    void oneDegreeOfLatitudeIsAboutOneEleventhOfEarth() {
        double meters = calculator.distanceMeters(new GeoPoint(0, 0), new GeoPoint(1, 0));
        assertThat(meters).isCloseTo(111_195, org.assertj.core.data.Offset.offset(50.0));
    }

    @Test
    void isSymmetric() {
        GeoPoint a = new GeoPoint(40.9923307, 29.1244229);
        GeoPoint b = new GeoPoint(40.986106, 29.1161293);
        assertThat(calculator.distanceMeters(a, b))
                .isCloseTo(calculator.distanceMeters(b, a), org.assertj.core.data.Offset.offset(0.0001));
    }
}
