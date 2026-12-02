package uk.ac.ed.acp.cw2.testsupport;

import uk.ac.ed.acp.cw2.dto.RestrictedAreaRequest;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.List;

/**
 * Independent oracle for R1/R3 path tests (LO2 section 2.3). Deliberately does NOT reuse
 * PathService/GeometricService's algorithms: point-in-polygon still uses ray casting (same
 * underlying idea as GeometricService.isInRegion, there is no other sane approach) but
 * segment intersection is solved with the parametric t/u line-intersection formula instead
 * of PathService's orientation-sign method, so the two implementations are unlikely to
 * share the same bug.
 */
public final class PathValidator {

    public static final double STEP = 0.00015;
    private static final double LENGTH_EPS = 1e-6;
    private static final double HOVER_EPS = 1e-9;
    private static final double ANGLE_EPS = 1e-3;

    private PathValidator() {}

    public record ValidationResult(boolean valid, int badIndex, String reason) {
        public static ValidationResult ok() {
            return new ValidationResult(true, -1, null);
        }

        public static ValidationResult fail(int index, String reason) {
            return new ValidationResult(false, index, reason);
        }
    }

    /**
     * Validates that every consecutive pair of points in {@code path} is either a hover
     * (identical point) or a single STEP-length move at a multiple of 22.5 degrees, and that
     * no move's destination lands inside/on a restricted area and no move's segment crosses one.
     */
    public static ValidationResult validate(List<LngLat> path, List<RestrictedAreaRequest> restrictedAreas) {
        if (path == null || path.size() < 2) {
            return ValidationResult.ok();
        }

        for (int i = 0; i < path.size() - 1; i++) {
            LngLat from = path.get(i);
            LngLat to = path.get(i + 1);
            double dx = to.lng() - from.lng();
            double dy = to.lat() - from.lat();
            double dist = Math.sqrt(dx * dx + dy * dy);
            boolean isHover = dist < HOVER_EPS;

            if (!isHover) {
                if (Math.abs(dist - STEP) > LENGTH_EPS) {
                    return ValidationResult.fail(i,
                            String.format("move %d has length %.9f, expected 0 (hover) or STEP (%.9f)", i, dist, STEP));
                }
                double angleDeg = Math.toDegrees(Math.atan2(dy, dx));
                if (angleDeg < 0) {
                    angleDeg += 360.0;
                }
                double nearestMultiple = Math.round(angleDeg / 22.5) * 22.5;
                double diff = Math.min(Math.abs(angleDeg - nearestMultiple), Math.abs(360.0 - Math.abs(angleDeg - nearestMultiple)));
                if (diff > ANGLE_EPS) {
                    return ValidationResult.fail(i,
                            String.format("move %d has angle %.6f degrees, not a multiple of 22.5", i, angleDeg));
                }
            }

            for (RestrictedAreaRequest area : restrictedAreas) {
                if (isPointInOrOnPolygon(to, area.vertices())) {
                    return ValidationResult.fail(i,
                            "move " + i + " ends inside/on restricted area '" + area.name() + "' at " + to);
                }
                if (!isHover && segmentCrossesPolygon(from, to, area.vertices())) {
                    return ValidationResult.fail(i,
                            "move " + i + " crosses restricted area '" + area.name() + "'");
                }
            }
        }

        return ValidationResult.ok();
    }

    /** Ray-casting point-in-polygon, treating the boundary (edges and vertices) as inside. */
    public static boolean isPointInOrOnPolygon(LngLat point, List<LngLat> vertices) {
        int n = vertices.size();
        for (int i = 0; i < n - 1; i++) {
            if (isPointOnSegment(point, vertices.get(i), vertices.get(i + 1))) {
                return true;
            }
        }

        boolean inside = false;
        double px = point.lng();
        double py = point.lat();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double xi = vertices.get(i).lng(), yi = vertices.get(i).lat();
            double xj = vertices.get(j).lng(), yj = vertices.get(j).lat();
            boolean crosses = ((yi > py) != (yj > py)) &&
                    (px < (xj - xi) * (py - yi) / (yj - yi) + xi);
            if (crosses) {
                inside = !inside;
            }
        }
        return inside;
    }

    /** Whether segment (from -> to) intersects any edge of the polygon, using the parametric t/u method. */
    public static boolean segmentCrossesPolygon(LngLat from, LngLat to, List<LngLat> vertices) {
        int n = vertices.size();
        for (int i = 0; i < n - 1; i++) {
            if (segmentsIntersect(from, to, vertices.get(i), vertices.get(i + 1))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Classic parametric line-segment intersection: solves
     *   P1 + t*(P2-P1) = P3 + u*(P4-P3)
     * for t, u and checks both lie in [0,1] (inclusive, so touching counts as intersecting).
     * Falls back to a collinear-overlap check when the segments are parallel.
     */
    public static boolean segmentsIntersect(LngLat p1, LngLat p2, LngLat p3, LngLat p4) {
        double x1 = p1.lng(), y1 = p1.lat();
        double x2 = p2.lng(), y2 = p2.lat();
        double x3 = p3.lng(), y3 = p3.lat();
        double x4 = p4.lng(), y4 = p4.lat();

        double denom = (x2 - x1) * (y4 - y3) - (y2 - y1) * (x4 - x3);

        if (Math.abs(denom) < 1e-15) {
            // Parallel (or collinear). Only an intersection if collinear AND overlapping.
            double cross = (x3 - x1) * (y2 - y1) - (y3 - y1) * (x2 - x1);
            if (Math.abs(cross) > 1e-12) {
                return false; // parallel but not collinear
            }
            return isPointOnSegment(p3, p1, p2) || isPointOnSegment(p4, p1, p2)
                    || isPointOnSegment(p1, p3, p4) || isPointOnSegment(p2, p3, p4);
        }

        double t = ((x3 - x1) * (y4 - y3) - (y3 - y1) * (x4 - x3)) / denom;
        double u = ((x3 - x1) * (y2 - y1) - (y3 - y1) * (x2 - x1)) / denom;

        double eps = 1e-9;
        return t >= -eps && t <= 1 + eps && u >= -eps && u <= 1 + eps;
    }

    /** Whether {@code point} lies on the closed segment [segStart, segEnd]. */
    public static boolean isPointOnSegment(LngLat point, LngLat segStart, LngLat segEnd) {
        double abx = segEnd.lng() - segStart.lng();
        double aby = segEnd.lat() - segStart.lat();
        double apx = point.lng() - segStart.lng();
        double apy = point.lat() - segStart.lat();

        double lenSq = abx * abx + aby * aby;
        if (lenSq < 1e-24) {
            return Math.abs(apx) < 1e-9 && Math.abs(apy) < 1e-9;
        }

        double t = (apx * abx + apy * aby) / lenSq;
        if (t < -1e-9 || t > 1 + 1e-9) {
            return false;
        }
        double closestX = segStart.lng() + t * abx;
        double closestY = segStart.lat() + t * aby;
        double distSq = (point.lng() - closestX) * (point.lng() - closestX)
                + (point.lat() - closestY) * (point.lat() - closestY);
        return distSq < 1e-16;
    }
}
