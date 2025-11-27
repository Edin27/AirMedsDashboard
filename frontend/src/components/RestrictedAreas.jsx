import React, { useEffect, useState } from 'react';
import { Polygon, Tooltip } from 'react-leaflet';
import apiService from '../services/apiService';
import {RESTRICTED_ZONE_CONFIG} from "../utils/constants";

/**
 * Display no-fly zones on the map
 */
const RestrictedAreas = () => {
    const [restrictedAreas, setRestrictedAreas] = useState([]);

    useEffect(() => {
        const fetchRestrictedAreas = async () => {
            try {
                const areas = await apiService.getRestrictedAreas();
                setRestrictedAreas(areas);
            } catch (error) {
                console.error('Failed to fetch restricted areas:', error);
            }
        };

        fetchRestrictedAreas();
    }, []);

    return (
        <>
            {restrictedAreas.map(area => {
                // Convert vertices to Leaflet format [lat, lng]
                const positions = area.vertices.map(v => [v.lat, v.lng]);

                return (
                    <Polygon
                        key={area.id}
                        positions={positions}
                        pathOptions={{
                            color: RESTRICTED_ZONE_CONFIG.color,
                            fillColor: RESTRICTED_ZONE_CONFIG.fillColor,
                            fillOpacity: RESTRICTED_ZONE_CONFIG.fillOpacity,
                            weight: RESTRICTED_ZONE_CONFIG.weight,
                            dashArray: '5, 5'
                        }}
                    >
                        <Tooltip permanent={false} direction="center">
                            <div style={{ textAlign: 'center' }}>
                                <strong>No-Fly Zone</strong>
                                <br />
                                {area.name}
                            </div>
                        </Tooltip>
                    </Polygon>
                );
            })}
        </>
    );
};

export default RestrictedAreas;

