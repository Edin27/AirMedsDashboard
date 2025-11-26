import React from 'react';
import { Polyline, CircleMarker, Popup } from 'react-leaflet';
import { PATH_CONFIG } from '../utils/constants';

/**
 * FlightPath
 * Displays flight paths for all batches with delivery points
 */
const FlightPath = ({ batches }) => {
    return (
        <>
            {batches.map((batch, batchIndex) => {
                // Define color
                const batchColor = PATH_CONFIG.colors[batchIndex % PATH_CONFIG.colors.length];

                return (
                    <React.Fragment key={batch.batchId}>
                        {batch.dronePaths?.map((dronePath, pathIndex) => {
                            return (
                                <React.Fragment key={`${batch.batchId}-${dronePath.droneId}`}>
                                    {/* Flight path for each delivery */}
                                    {dronePath.deliveries?.map((delivery, deliveryIndex) => {
                                        const pathCoordinates = delivery.flightPath.map(point => [
                                            point.lat,
                                            point.lng
                                        ]);

                                        return (
                                            <React.Fragment key={`${dronePath.droneId}-${deliveryIndex}`}>
                                                {/* Draw the flight path line */}
                                                <Polyline
                                                    positions={pathCoordinates}
                                                    pathOptions={{
                                                        color: batchColor,
                                                        weight: PATH_CONFIG.weight,
                                                        opacity: PATH_CONFIG.opacity,
                                                        dashArray: delivery.deliveryId === null ? '10, 10' : undefined
                                                    }}
                                                />

                                                {/* Mark delivery points where hover occurs */}
                                                {findDeliveryPoints(delivery.flightPath).map((point, idx) => (
                                                    <CircleMarker
                                                        key={`delivery-${deliveryIndex}-${idx}`}
                                                        center={[point.lat, point.lng]}
                                                        radius={8}
                                                        pathOptions={{
                                                            color: '#FFF',
                                                            fillColor: batchColor,
                                                            fillOpacity: 0.9,
                                                            weight: 2
                                                        }}
                                                    >
                                                        <Popup>
                                                            <div>
                                                                <h4 style={{ margin: '0 0 8px 0' }}>
                                                                    {delivery.deliveryId ? 'Delivery Point' : 'Service Point'}
                                                                </h4>
                                                                {delivery.deliveryId && (
                                                                    <p style={{ margin: '4px 0' }}>
                                                                        <strong>Delivery ID:</strong> {delivery.deliveryId}
                                                                    </p>
                                                                )}
                                                                <p style={{ margin: '4px 0', fontSize: '11px', color: '#666' }}>
                                                                    {point.lat.toFixed(6)}, {point.lng.toFixed(6)}
                                                                </p>
                                                            </div>
                                                        </Popup>
                                                    </CircleMarker>
                                                ))}
                                            </React.Fragment>
                                        );
                                    })}
                                </React.Fragment>
                            );
                        })}

                        {/* Batch label */}
                        {batch.dronePaths?.[0]?.deliveries?.[0]?.flightPath?.[0] && (
                            <CircleMarker
                                center={[
                                    batch.dronePaths[0].deliveries[0].flightPath[0].lat,
                                    batch.dronePaths[0].deliveries[0].flightPath[0].lng
                                ]}
                                radius={12}
                                pathOptions={{
                                    color: batchColor,
                                    fillColor: batchColor,
                                    fillOpacity: 0.8,
                                    weight: 3
                                }}
                            >
                                <Popup>
                                    <div>
                                        <h4 style={{ margin: '0 0 8px 0' }}>Batch {batch.batchId}</h4>
                                        <p style={{ margin: '4px 0' }}>
                                            <strong>Drones:</strong> {batch.dronePaths?.length || 0}
                                        </p>
                                        <p style={{ margin: '4px 0' }}>
                                            <strong>Total Cost:</strong> {batch.totalCost?.toFixed(2) || 'N/A'}
                                        </p>
                                        <p style={{ margin: '4px 0' }}>
                                            <strong>Total Moves:</strong> {batch.totalMoves || 'N/A'}
                                        </p>
                                    </div>
                                </Popup>
                            </CircleMarker>
                        )}
                    </React.Fragment>
                );
            })}

        </>
    );
};

/**
 * Find delivery points in flight path
 * consecutive identical coordinates = hover = delivery point
 */
function findDeliveryPoints(flightPath) {
    const deliveryPoints = [];

    for (let i = 0; i < flightPath.length - 1; i++) {
        const current = flightPath[i];
        const next = flightPath[i + 1];

        // Check if positions are identical (hover point)
        if (Math.abs(current.lat - next.lat) < 1e-12 &&
            Math.abs(current.lng - next.lng) < 1e-12) {
            // Only add if not already added
            if (!deliveryPoints.some(p =>
                Math.abs(p.lat - current.lat) < 1e-12 &&
                Math.abs(p.lng - current.lng) < 1e-12
            )) {
                deliveryPoints.push(current);
            }
        }
    }

    return deliveryPoints;
}

export default FlightPath;
