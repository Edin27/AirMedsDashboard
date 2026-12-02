package uk.ac.ed.acp.cw2.testsupport;

import uk.ac.ed.acp.cw2.dto.CalcDeliveryPathResponse;
import uk.ac.ed.acp.cw2.dto.Delivery;
import uk.ac.ed.acp.cw2.dto.Drone;
import uk.ac.ed.acp.cw2.dto.DronePath;
import uk.ac.ed.acp.cw2.dto.MedDispatchRec;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Independent oracle for R3-S6: re-derives moves and cost directly from the raw flight-path
 * coordinates in a CalcDeliveryPathResponse, without calling any PathService method, and
 * checks the result against what the service reported and against maxMoves/maxCost.
 */
public final class PlanChecker {

    private PlanChecker() {}

    public record PlanCheckResult(boolean valid, List<String> violations, int recomputedTotalMoves, double recomputedTotalCost) {}

    public static PlanCheckResult check(
            CalcDeliveryPathResponse response,
            Map<String, Drone> dronesById,
            Map<Integer, MedDispatchRec> dispatchesById
    ) {
        List<String> violations = new ArrayList<>();
        int grandTotalMoves = 0;
        double grandTotalCost = 0.0;

        for (DronePath dp : response.dronePaths()) {
            Drone drone = dronesById.get(dp.droneId());
            if (drone == null) {
                violations.add("Unknown drone id in plan: " + dp.droneId());
                continue;
            }

            int droneMoves = 0;
            List<Integer> realDeliveryIds = new ArrayList<>();
            for (Delivery d : dp.deliveries()) {
                List<LngLat> fp = d.flightPath();
                if (fp == null || fp.size() < 2) {
                    violations.add("Drone " + dp.droneId() + " delivery " + d.deliveryId() + " has a degenerate flight path");
                    continue;
                }
                droneMoves += fp.size() - 1;
                if (d.deliveryId() != null) {
                    realDeliveryIds.add(d.deliveryId());
                }
            }

            double droneCost = droneMoves * drone.capability().costPerMove()
                    + drone.capability().costInitial()
                    + drone.capability().costFinal();

            if (droneMoves > drone.capability().maxMoves()) {
                violations.add("Drone " + dp.droneId() + " used " + droneMoves
                        + " moves, exceeding maxMoves " + drone.capability().maxMoves());
            }

            if (!realDeliveryIds.isEmpty()) {
                double costPerDelivery = droneCost / realDeliveryIds.size();
                for (Integer deliveryId : realDeliveryIds) {
                    MedDispatchRec dispatch = dispatchesById.get(deliveryId);
                    if (dispatch == null) {
                        continue;
                    }
                    Double maxCost = dispatch.requirements().maxCost();
                    if (maxCost != null && costPerDelivery > maxCost + 1e-6) {
                        violations.add("Delivery " + deliveryId + " cost share " + costPerDelivery
                                + " exceeds its maxCost " + maxCost);
                    }
                }
            }

            grandTotalMoves += droneMoves;
            grandTotalCost += droneCost;
        }

        if (response.totalMoves() != null && grandTotalMoves != response.totalMoves()) {
            violations.add("Recomputed total moves " + grandTotalMoves + " != reported " + response.totalMoves());
        }
        if (response.totalCost() != null) {
            double tolerance = 1e-6 * Math.max(1.0, Math.abs(response.totalCost()));
            if (Math.abs(grandTotalCost - response.totalCost()) > tolerance) {
                violations.add("Recomputed total cost " + grandTotalCost + " != reported " + response.totalCost());
            }
        }

        return new PlanCheckResult(violations.isEmpty(), violations, grandTotalMoves, grandTotalCost);
    }
}
