package uk.ac.ed.acp.cw2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uk.ac.ed.acp.cw2.dto.*;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.model.Region;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GeometricServiceTest {

    private static GeometricService geometricService;
    private static final double TOLERANCE = 1e-12;

    @BeforeEach
    void setUp() {
        geometricService = new GeometricService();
    }

    @Test
    @DisplayName("distanceTo return correct Euclidean distance between 2 positions")
    public void distanceBetween2Positions() {
        LngLat position1 = new LngLat( -3.192473, 55.946233);
        LngLat position2 = new LngLat( -3.192473, 55.942617);

        double distance = geometricService.distanceTo(new LngLatPairRequest(position1, position2));
        assertEquals(0.003616, distance, TOLERANCE);
    }

    @Test
    @DisplayName("distanceTo between same position return zero distance")
    public void distanceSamePosition() {
        LngLat position1 = new LngLat( -3.192473, 55.946233);
        LngLat position2 = new LngLat( -3.192473, 55.946233);

        double distance = geometricService.distanceTo(new LngLatPairRequest(position1, position2));
        assertEquals(0.0, distance, TOLERANCE);
    }

    @Test
    @DisplayName("isCloseTo returns false when position pair is not close (distance >= 0.00015)")
    public void greatDistanceReturnsFalse(){
        LngLat position1 = new LngLat( -3.192473, 55.946233);
        LngLat position2 = new LngLat( -3.192473, 55.942617);

        boolean isCloseTo = geometricService.isCloseTo(new LngLatPairRequest(position1, position2));
        assertFalse(isCloseTo, "Test value is not false");
    }

    @Test
    @DisplayName("isCloseTo returns true when position pair is close (distance < 0.00015)")
    public void smallDistanceReturnsTrue(){
        LngLat position1 = new LngLat( -3.192473, 55.946233);
        LngLat position2 = new LngLat( -3.192473, 55.946237);

        boolean isCloseTo = geometricService.isCloseTo(new LngLatPairRequest(position1, position2));
        assertTrue(isCloseTo, "Test value is not true");
    }


    @Test
    @DisplayName("isCloseTo returns false when position pair is exactly 0.00015 apart")
    public void positionsAtBoundaryReturnFalse(){
        // Use 0.00015000001 distance apart due to floating-point precision issue
        LngLat position1 = new LngLat( -3.192473, 55.946233);
        LngLat position2 = new LngLat( -3.192473, 55.946383);

        boolean isCloseTo = geometricService.isCloseTo(new LngLatPairRequest(position1, position2));
        assertFalse(isCloseTo, "Test value is not false");
    }

    @Test
    @DisplayName("Calculate next position from a starting point and an angle")
    public void nextPosition(){
        LngLat start = new LngLat( -3.192473, 55.946233);
        double angle = 45;

        LngLat nextPosition = geometricService.nextPosition(new NextPositionRequest(start, angle));
        assertEquals(-3.192366933982822, nextPosition.lng(),TOLERANCE);
        assertEquals(55.946339066017174, nextPosition.lat(),TOLERANCE);
    }

    @Test
    @DisplayName("isInRegion returns true if a point is in a region")
    public void pointIsWithinRegion(){
        LngLat position = new LngLat(0.5, 40.0);
        List<LngLat> vertices = new ArrayList<>();
        vertices.add(new LngLat(-3.2, 30.0));
        vertices.add(new LngLat(-3.0, 55.0));
        vertices.add(new LngLat(1.0, 55.9));
        vertices.add(new LngLat(1.5, 30.2));
        vertices.add(new LngLat(-3.2, 30.0));
        Region region = new Region("central", vertices);
        boolean isInRegion = geometricService.isInRegion(
                new IsInRegionRequest(position, region));

        assertTrue(isInRegion, "Test value is not true");
    }

    @Test
    @DisplayName("isInRegion returns false if a point is outside a region")
    public void pointIsOutsideRegion(){
        LngLat position = new LngLat(-4.00001, 70.00001);
        List <LngLat> vertices = new ArrayList<>();
        vertices.add(new LngLat(-3.192473, 55.946233));
        vertices.add(new LngLat(-3.192460, 60.942617));
        vertices.add(new LngLat(-3.184319, 60.942617));
        vertices.add(new LngLat(-3.184319, 55.946233));
        vertices.add(new LngLat(-3.192473, 55.946233));
        Region region = new Region("central", vertices);
        boolean isInRegion = geometricService.isInRegion(
                new IsInRegionRequest(position, region));

        assertFalse(isInRegion, "Test value is not false");
    }

    @Test
    @DisplayName("isInRegion returns true if a point is on the vertex")
    public void pointIsOnTheVertex(){
        LngLat position = new LngLat(1.0, 55.9);
        List<LngLat> vertices = new ArrayList<>();
        vertices.add(new LngLat(-3.2, 30.0));
        vertices.add(new LngLat(-3.0, 55.0));
        vertices.add(new LngLat(1.0, 55.9));
        vertices.add(new LngLat(1.5, 30.2));
        vertices.add(new LngLat(-3.2, 30.0));
        Region region = new Region("central", vertices);
        boolean isInRegion = geometricService.isInRegion(
                new IsInRegionRequest(position, region));

        assertTrue(isInRegion, "Test value is not true");
    }

    @Test
    @DisplayName("isInRegion returns true if a point is on the border")
    public void pointIsOnTheBorder(){
        LngLat position = new LngLat(1.2, 45.62);
        List<LngLat> vertices = new ArrayList<>();
        vertices.add(new LngLat(-3.2, 30.0));
        vertices.add(new LngLat(-3.0, 55.0));
        vertices.add(new LngLat(1.0, 55.9));
        vertices.add(new LngLat(1.5, 30.2));
        vertices.add(new LngLat(-3.2, 30.0));
        Region region = new Region("central", vertices);
        boolean isInRegion = geometricService.isInRegion(
                new IsInRegionRequest(position, region));

        assertTrue(isInRegion, "Test value is not true");
    }

    @Test
    @DisplayName("isInRegion returns false when point is on the infinite line but not within the line segment")
    public void pointIsNotOnLineSegment(){
        LngLat position = new LngLat(10.0, 55.0);
        List<LngLat> vertices = new ArrayList<>();
        vertices.add(new LngLat(-3.0, 30.0));
        vertices.add(new LngLat(-3.0, 55.0));
        vertices.add(new LngLat(1.0, 55.0));
        vertices.add(new LngLat(1.0, 30.0));
        vertices.add(new LngLat(-3.0, 30.0));
        Region region = new Region("central", vertices);
        boolean isInRegion = geometricService.isInRegion(
                new IsInRegionRequest(position, region));

        assertFalse(isInRegion, "Test value is not false");
    }

}
