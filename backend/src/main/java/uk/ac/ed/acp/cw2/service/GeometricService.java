package uk.ac.ed.acp.cw2.service;

import org.springframework.stereotype.Service;
import uk.ac.ed.acp.cw2.dto.IsInRegionRequest;
import uk.ac.ed.acp.cw2.dto.NextPositionRequest;
import uk.ac.ed.acp.cw2.dto.LngLatPairRequest;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.List;

import static java.lang.Math.*;
import static java.lang.Math.cos;
import static java.lang.Math.sin;

@Service
public class GeometricService {

    public static final double STEP = 0.00015;

    //TOLERANCE is a small deviation allowed to avoid rounding errors in calculations with double-precision numbers
    public static final double TOLERANCE = 1e-12;

    /**
     * Calculate Euclidean distance between two positions
     */
    public double distanceTo(LngLatPairRequest positions){
        LngLat position1 = positions.position1();
        LngLat position2 = positions.position2();
        double lngDiff = position1.lng() - position2.lng();
        double latDiff = position1.lat() - position2.lat();

        return sqrt(pow(lngDiff, 2) + pow(latDiff, 2));
    }

    /**
     * Check if 2 positions are close to each other (ie: Euclidean distance < 0.00015)
     */
    public boolean isCloseTo(LngLatPairRequest positions){
        return distanceTo(positions) < STEP - TOLERANCE;
    }

    /**
     * Calculate the next position from a starting point,
     * an angle where 0 deg means go East, 90 means go North etc.
     * and a step of 0.00015
     */
    public LngLat nextPosition(NextPositionRequest nextPositionRequest){
        double lng = nextPositionRequest.start().lng();
        double lat = nextPositionRequest.start().lat();
        double angle = toRadians(nextPositionRequest.angle());

        double nextlng = STEP * cos(angle) + lng;
        double nextlat = STEP * sin(angle) + lat;

        return new LngLat(nextlng, nextlat);
    }

    /**
     * Check if a point is on a line segment
     */
    public boolean isOnBorder(LngLat position, LngLat ver1, LngLat ver2) {
        double lng = position.lng();
        double lat = position.lat();
        double lng1 = ver1.lng();
        double lat1 = ver1.lat();
        double lng2 = ver2.lng();
        double lat2 = ver2.lat();

        //Check if the gradient of line from ver1 to position is same as gradient of line from ver2 to ver1.
        //Should output zero if same gradient and hence parallel and the 3 points are on the same line
        double checkGradients = (lat2 - lat1) * (lng - lng1) - (lat - lat1) * (lng2 - lng1);
        if (abs(checkGradients) > TOLERANCE){
            return false;
        }

        //Check if position is between segment bounds
        return  (lng <= max(lng1, lng2)) &&
                (lng >= min(lng1, lng2)) &&
                (lat <= max(lat1, lat2)) &&
                (lat >= min(lat1, lat2));

    }

    /**
     * Check if a point is in a region and on the border of the region
     */
    public boolean isInRegion(IsInRegionRequest isInRegionRequest){
        List <LngLat> vertices = isInRegionRequest.region().vertices();

        LngLat pos = isInRegionRequest.position();
        double lng = pos.lng();
        double lat = pos.lat();
        boolean inRegion = false;
        int n = vertices.size();

        // Use ray casting algorithm
        // to check how many times a ray from position to infinitely right intersects with the polygon boundary
        for(int ver1 = 0 ; ver1 < n-1; ver1++ ){
            int ver2 = ver1 + 1;
            Double lng1 = vertices.get(ver1).lng();
            Double lat1 = vertices.get(ver1).lat();
            Double lng2 = vertices.get(ver2).lng();
            Double lat2 = vertices.get(ver2).lat();

            //Check if position is on vertex
            if(pos.equals(vertices.get(ver1)) || pos.equals(vertices.get(ver2))){
                return true;
            }

            //Check if position is on border
            if(isOnBorder(pos, vertices.get(ver1), vertices.get(ver2))){
                return true;
            }

            boolean intersect = (lat > lat1 != lat > lat2) &&
                    (lng < ((lng2 - lng1) * (lat - lat1) / (lat2 - lat1)) + lng1);

            if(intersect){
                inRegion = !inRegion;
            }
        }
        return  inRegion;
    }

}
