import React, { useEffect, useRef } from 'react';
import { useMap } from 'react-leaflet';
import L from 'leaflet';
import { STATUS_COLORS } from '../utils/constants';

/**
 * DroneMarker - Displays a single drone on the map with status indicator
 */
const DroneMarker = ({ drone }) => {
    const { droneId, position, status, progress } = drone;
    const map = useMap();
    const markerRef = useRef(null);

    useEffect(() => {
        // Validate position
        if (!position || typeof position.lat !== 'number' || typeof position.lng !== 'number') {
            console.error(`Invalid position for drone ${droneId}:`, position);
            return;
        }

        console.log(`Creating marker for drone ${droneId} at`, position);

        // Create custom icon based on drone status
        const droneIcon = L.divIcon({
            className: '', // IMPORTANT: Empty string to avoid Leaflet's default styling
            html: `
          <div class="custom-drone-marker" style="
            position: absolute;
            width: 40px;
            height: 40px;
          ">
            <div style="
              width: 40px;
              height: 40px;
              background: ${STATUS_COLORS[status] || STATUS_COLORS.idle};
              border: 3px solid white;
              border-radius: 50%;
              display: flex;
              align-items: center;
              justify-content: center;
              box-shadow: 0 2px 8px rgba(0,0,0,0.3);
              font-size: 20px;
            ">
              ${getStatusIcon(status)}
            </div>
            ${status === 'delivering' ? `
              <div style="
                position: absolute;
                top: -5px;
                right: -5px;
                width: 15px;
                height: 15px;
                background: #F39C12;
                border: 2px solid white;
                border-radius: 50%;
                animation: pulse 1s infinite;
              "></div>
            ` : ''}
          </div>
        `,
            iconSize: [40, 40],
            iconAnchor: [20, 20],
        });

        // Create marker if it doesn't exist
        if (!markerRef.current) {
            markerRef.current = L.marker([position.lat, position.lng], {
                icon: droneIcon,
                zIndexOffset: 1000 // Keep drones on top
            }).addTo(map);

            // Add popup
            markerRef.current.bindPopup(`
                <div style="min-width: 150px;">
                    <h3 style="margin: 0 0 8px 0;">Drone ${droneId}</h3>
                    <p style="margin: 4px 0;"><strong>Status:</strong> ${status}</p>
                    <p style="margin: 4px 0;"><strong>Progress:</strong> ${Math.round(progress)}%</p>
                    <p style="margin: 4px 0; font-size: 11px; color: #666;">
                        Position: ${position.lat.toFixed(6)}, ${position.lng.toFixed(6)}
                    </p>
                </div>
            `);

            // Add tooltip
            markerRef.current.bindTooltip(`Drone ${droneId} - ${status}`, {
                direction: 'top',
                offset: [0, -20],
                opacity: 0.9
            });
        }

        // Cleanup function
        return () => {
            if (markerRef.current) {
                map.removeLayer(markerRef.current);
                markerRef.current = null;
            }
        };
    }, [map, droneId]); // Only run once when component mounts

    // Update position, icon, and popup when they change
    useEffect(() => {
        if (!markerRef.current) return;

        if (!position || typeof position.lat !== 'number' || typeof position.lng !== 'number') {
            console.error(`Invalid position update for drone ${droneId}:`, position);
            return;
        }

        console.log(`Updating drone ${droneId} to [${position.lat}, ${position.lng}] - ${status}`);

        // Update position - THIS IS CRITICAL
        markerRef.current.setLatLng([position.lat, position.lng]);

        // Update icon
        const droneIcon = L.divIcon({
            className: '', // IMPORTANT: Empty string
            html: `
          <div class="custom-drone-marker" style="
            position: absolute;
            width: 40px;
            height: 40px;
          ">
            <div style="
              width: 40px;
              height: 40px;
              background: ${STATUS_COLORS[status] || STATUS_COLORS.idle};
              border: 3px solid white;
              border-radius: 50%;
              display: flex;
              align-items: center;
              justify-content: center;
              box-shadow: 0 2px 8px rgba(0,0,0,0.3);
              font-size: 20px;
            ">
              ${getStatusIcon(status)}
            </div>
            ${status === 'delivering' ? `
              <div style="
                position: absolute;
                top: -5px;
                right: -5px;
                width: 15px;
                height: 15px;
                background: #F39C12;
                border: 2px solid white;
                border-radius: 50%;
                animation: pulse 1s infinite;
              "></div>
            ` : ''}
          </div>
        `,
            iconSize: [40, 40],
            iconAnchor: [20, 20],
        });
        markerRef.current.setIcon(droneIcon);

        // Update popup content
        markerRef.current.setPopupContent(`
            <div style="min-width: 150px;">
                <h3 style="margin: 0 0 8px 0;">Drone ${droneId}</h3>
                <p style="margin: 4px 0;"><strong>Status:</strong> ${status}</p>
                <p style="margin: 4px 0;"><strong>Progress:</strong> ${Math.round(progress)}%</p>
                <p style="margin: 4px 0; font-size: 11px; color: #666;">
                    Position: ${position.lat.toFixed(6)}, ${position.lng.toFixed(6)}
                </p>
            </div>
        `);

        // Update tooltip
        markerRef.current.setTooltipContent(`Drone ${droneId} - ${status}`);

    }, [position, status, progress, droneId]);

    return null;
};

/**
 * Get emoji for drone status
 */
function getStatusIcon(status) {
    const icons = {
        idle: '🛑',
        flying: '✈️',
        delivering: '📦',
        returning: '🔙',
        completed: '✅',
    };
    return icons[status] || '🚁';
}

export default DroneMarker;
