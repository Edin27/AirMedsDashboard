package uk.ac.ed.acp.cw2.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.Objects;

@Data
@AllArgsConstructor
public class PathNode implements Comparable<PathNode>{ // Comparable interface allow objects of a class to be compared to each other
    private LngLat position;
    private PathNode parent;
    // Cost from start to this node
    private double gCost;
    // Straight-line cost from this node to destination
    private double hCost;

    public double getFCost(){
        return gCost + hCost;
    }

    @Override // Replace inherited behavior
    public int compareTo(PathNode other){
        // 0: if a == b; -ve: if a < b; +ve: if a > b
        return Double.compare(this.getFCost(), other.getFCost());
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PathNode pathNode = (PathNode) obj;
        return Objects.equals(position, pathNode.position);
    }

    @Override
    public int hashCode(){
        // Get a numeric representation of the contents of an object
        return Objects.hash(position);
    }
}
