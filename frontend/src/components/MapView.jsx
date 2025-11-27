import React, { useState } from 'react';
import { MapContainer, TileLayer, useMap } from 'react-leaflet';
import {EDINBURGH_CENTER, MAP_CONFIG, RESTRICTED_ZONE_CONFIG} from '../utils/constants';
import FlightPathLayer from './FlightPath';
import DroneMarker from './DroneMarker';
import WeatherOverlay from './WeatherOverlay';
import RestrictedAreas from "./RestrictedAreas";
/**
 * MapView
 * Main map displaying all flight data
 */
const MapView = ({ batches, activeDrones, weatherEnabled }) => {
    const [mapBounds, setMapBounds] = useState(null);

    return (
        <div style={styles.mapContainer}>
            <MapContainer
                center={[EDINBURGH_CENTER.lat, EDINBURGH_CENTER.lng]}
                zoom={MAP_CONFIG.defaultZoom}
                style={styles.map}
                maxZoom={MAP_CONFIG.maxZoom}
                minZoom={MAP_CONFIG.minZoom}
            >
                <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                />

                {/* Map bounds tracker for weather overlay */}
                <BoundsTracker onBoundsChange={setMapBounds} />

                {/* Flight paths for all batches */}
                <FlightPathLayer batches={batches} />

                {/* Active drone markers */}
                {activeDrones.map(drone => (
                    <DroneMarker
                        key={drone.droneId}
                        drone={drone}
                    />
                ))}

                {/* Weather overlay*/}
                {weatherEnabled && <WeatherOverlay bounds={mapBounds} enabled={weatherEnabled} />}
                <RestrictedAreas />
            </MapContainer>

            {/* Map controls */}
            <div style={styles.controls}>
                <div style={styles.legend}>
                    <div style={styles.legendTitle}>Legend</div>
                    <div style={styles.legendItem}>
                        <span style={{fontSize: '20px'}}>✈️</span>
                        <span>Flying</span>
                    </div>
                    <div style={styles.legendItem}>
                        <span style={{fontSize: '20px'}}>📦</span>
                        <span>Delivering</span>
                    </div>
                    <div style={styles.legendItem}>
                        <span style={{fontSize: '20px'}}>🔙</span>
                        <span>Returning</span>
                    </div>
                    <div style={styles.legendItem}>
                        <span style={{fontSize: '20px'}}>✅</span>
                        <span>Completed</span>
                    </div>
                    <div style={styles.legendItem}>
                        <div style={{
                            ...styles.legendColor,
                            background: RESTRICTED_ZONE_CONFIG.fillColor,
                            opacity: RESTRICTED_ZONE_CONFIG.fillOpacity,
                            border: '2px dashed #85082D'
                        }}></div>
                        <span>No-Fly Zone</span>
                    </div>
                </div>
            </div>
        </div>
    );
};


/**
 * Component to track map bounds changes
 */
const BoundsTracker = ({ onBoundsChange }) => {
    const map = useMap();

    React.useEffect(() => {
        const updateBounds = () => {
            const bounds = map.getBounds();
            onBoundsChange({
                north: bounds.getNorth(),
                south: bounds.getSouth(),
                east: bounds.getEast(),
                west: bounds.getWest()
            });
        };

        map.on('moveend', updateBounds);
        updateBounds(); // Initial bounds

        return () => {
            map.off('moveend', updateBounds);
        };
    }, [map, onBoundsChange]);

    return null;
};

const styles = {
    mapContainer: {
        position: 'relative',
        height: '100%',
        width: '100%',
        borderRadius: '8px',
        overflow: 'hidden',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
    },
    map: {
        height: '100%',
        width: '100%'
    },
    controls: {
        position: 'absolute',
        top: '10px',
        right: '10px',
        zIndex: 1000
    },
    legend: {
        background: 'white',
        borderRadius: '8px',
        padding: '12px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.15)',
        minWidth: '150px'
    },
    legendTitle: {
        fontWeight: 'bold',
        marginBottom: '8px',
        fontSize: '14px',
        borderBottom: '1px solid #DDD',
        paddingBottom: '4px'
    },
    legendItem: {
        display: 'flex',
        alignItems: 'center',
        gap: '8px',
        marginBottom: '6px',
        fontSize: '13px'
    },
    legendColor: {
        width: '20px',
        height: '20px',
        borderRadius: '3px',
        border: '1px solid #E3E3E3',
        flexShrink: 0,
        marginLeft: 3,
        marginRight: 5

    }
};

export default MapView;