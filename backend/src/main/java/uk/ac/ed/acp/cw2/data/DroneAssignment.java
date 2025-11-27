package uk.ac.ed.acp.cw2.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import uk.ac.ed.acp.cw2.dto.Drone;
import uk.ac.ed.acp.cw2.dto.MedDispatchRec;
import uk.ac.ed.acp.cw2.dto.ServicePoint;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class DroneAssignment {
    private Drone drone;
    private ServicePoint servicePoint;
    private List<MedDispatchRec> medDispatchRecs;
    private double totalMoves;
    private double totalCost;
    private Map<String, List<LngLat>> calculatedPaths;

    public DroneAssignment(Drone drone, ServicePoint servicePoint, List<MedDispatchRec> medDispatchRecs) {
        this.drone = drone;
        this.servicePoint = servicePoint;
        this.medDispatchRecs = medDispatchRecs;
        this.totalMoves = 0.0;
        this.totalCost = 0.0;
    }

}
