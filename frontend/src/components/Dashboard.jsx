import React, { useState, useEffect, useCallback } from 'react';
import MapView from './MapView';
import InputPanel from './InputPanel';
import ActiveFlightsPanel from './ActiveFlightsPanels';
import AlertsPanel from './AlertsPanel';
import PredictionsPanel from './PredictionsPanel';
import apiService from '../services/apiService';
import {DroneAnimator} from '../utils/droneAnimator';
//import { generateWeatherAlert, generateDelayAlert } from './AlertsPanel';

const Dashboard = () => {
    //batches is the current delivery batch; setBatches is a function to add new batch
    const [batches, setBatches] = useState([]);
    const [activeDrones, setActiveDrones] = useState([]);
    const [animators, setAnimators] = useState({});
    const [alerts, setAlerts] = useState([]);
    const [isProcessing, setIsProcessing] = useState(false);
    const [weatherEnabled, setWeatherEnabled] = useState(false);
    const [nextBatchId, setNextBatchId] = useState(1);

    //async - Wait to get a response from backend
    const handleAddBatch = async (medDispatchRecs) => {
        setIsProcessing(true);
        try {
            console.log('Sending request to backend');
            const pathData = await apiService.calculateDeliveryPath(medDispatchRecs);
            console.log('Received backend response:', pathData);

            if (!pathData || !pathData.dronePaths) {
                throw new Error('Invalid backend response');
            }

            const newBatch = {
                batchId: nextBatchId,
                medDispatchRecs,
                ...pathData,
                addedAt: new Date()
            };

            setBatches(prev => [...prev, newBatch]);
            setNextBatchId(prev => prev + 1);
            startBatchAnimations(newBatch);

            addAlert({
                severity: 'info',
                title: 'Batch added',
                message: `Batch ${nextBatchId} with ${pathData.dronePaths?.length || 0} drone(s)`,
                timestamp: new Date()
            });
        } catch (error) {
            console.error('Error:', error);
            addAlert({
                severity: 'critical',
                title: 'Failed to add batch',
                message: error.message,
                timestamp: new Date()
            });
        } finally {
            setIsProcessing(false);
        }
    };

    const startBatchAnimations = (batch) => {
        const newAnimators = {};

        batch.dronePaths?.forEach(dronePath => {
            const droneId = `${batch.batchId}-${dronePath.droneId}`;
            console.log(`Setting up drone ${droneId}`);

            // Build complete flight path
            const fullFlightPath = [];
            //?. means only loop if dronePaths exists
            dronePath.deliveries?.forEach((delivery, idx) => {
                console.log(`Delivery ${idx}: ${delivery.flightPath?.length || 0} points`);
                const isReturnTrip = delivery.deliveryId === null;

                delivery.flightPath?.forEach((coord, coordIdx) => {
                    // Validate coordinate has both lat and lng
                    if (!coord || typeof coord.lat !== 'number' || typeof coord.lng !== 'number') {
                        console.warn(`Invalid coordinate at ${coordIdx}:`, coord);
                        return;
                    }

                    // Ensure proper format
                    fullFlightPath.push({
                        lat: Number(coord.lat),
                        lng: Number(coord.lng),
                        isReturn: isReturnTrip
                    });
                });
            });

            if (fullFlightPath.length === 0) {
                console.error(`No valid path for drone ${droneId}`);
                return;
            }

            console.log(`Drone ${droneId}: ${fullFlightPath.length} waypoints`);
            console.log(`Start: [${fullFlightPath[0].lat}, ${fullFlightPath[0].lng}]`);
            console.log(`End: [${fullFlightPath[fullFlightPath.length-1].lat}, ${fullFlightPath[fullFlightPath.length-1].lng}]`);

            // Initial drone state
            // Initial drone state
            const initialDrone = {
                droneId,
                realDroneId: dronePath.droneId,
                batchId: batch.batchId,
                position: fullFlightPath[0],
                status: 'idle',
                progress: 0
            };

            setActiveDrones(prev => [...prev, initialDrone]);


            // Create and start animator
            const animator = new DroneAnimator(
                droneId,
                fullFlightPath,
                (posUpdate) => {
                    handleDronePositionUpdate(posUpdate);
                },
                (id) => handleDroneComplete(id)
            );






            newAnimators[droneId] = animator;

            setTimeout(() => {
                console.log(`Starting animation for ${droneId}`);
                animator.start();
            }, 500);
        });

        setAnimators(prev => ({ ...prev, ...newAnimators }));
    };

    //useCallback cache the result of a function so that it does not need to be recalculated.
    const handleDronePositionUpdate = useCallback((update) => {
        console.log(`${update.droneId}: ${update.status} at [${update.position.lat.toFixed(6)}, ${update.position.lng.toFixed(6)}]`);

        setActiveDrones(prev =>
            prev.map(drone =>
                drone.droneId === update.droneId
                    ? { ...drone, ...update }
                    : drone
            )
        );
    }, []);

    const handleDroneComplete = useCallback((droneId) => {
        console.log(`Completed: ${droneId}`);

        setActiveDrones(prev =>
            prev.map(drone =>
                drone.droneId === droneId
                    ? { ...drone, status: 'completed', progress: 100 }
                    : drone
            )
        );

        addAlert({
            severity: 'info',
            title: 'Delivery completed',
            message: `Drone ${droneId.split('-')[1]} finished`,
            timestamp: new Date()
        });

        setAnimators(prev => {
            const newAnimators = { ...prev };
            if (newAnimators[droneId]) {
                newAnimators[droneId].stop();
                delete newAnimators[droneId];
            }
            return newAnimators;
        });
    }, []);

    const handleRemoveBatch = (batchId) => {
        Object.keys(animators).forEach(droneId => {
            if (droneId.startsWith(`${batchId}-`)) {
                animators[droneId].stop();
            }
        });

        setBatches(prev => prev.filter(b => b.batchId !== batchId));
        setActiveDrones(prev => prev.filter(d => d.batchId !== batchId));

        setAnimators(prev => {
            const newAnimators = { ...prev };
            Object.keys(newAnimators).forEach(droneId => {
                if (droneId.startsWith(`${batchId}-`)) {
                    delete newAnimators[droneId];
                }
            });
            return newAnimators;
        });
    };

    const addAlert = (alert) => {
        setAlerts(prev => [alert, ...prev].slice(0, 10));
    };

    const handleClearAll = () => {
        Object.values(animators).forEach(animator => animator.stop());
        setBatches([]);
        setActiveDrones([]);
        setAnimators({});
        setAlerts([]);
        setNextBatchId(1);
    };

    useEffect(() => {
        return () => {
            Object.values(animators).forEach(animator => animator.stop());
        };
    }, []);

    return (
        <div style={styles.dashboard}>
            <header style={styles.header}>
                <h1 style={styles.title}>AirMed Dashboard</h1>
                <div style={styles.headerControls}>
                    <label style={styles.toggleLabel}>
                        <input
                            type="checkbox"
                            checked={weatherEnabled}
                            onChange={(e) => setWeatherEnabled(e.target.checked)}
                            style={styles.checkbox}
                        />
                        Weather Overlay
                    </label>
                    <button
                        onClick={handleClearAll}
                        style={styles.clearButton}
                        disabled={batches.length === 0}
                    >
                        Clear All
                    </button>
                </div>
            </header>

            <div style={styles.content}>
                <div style={styles.sidebar}>
                    <InputPanel onAddBatch={handleAddBatch} isProcessing={isProcessing} />
                    <ActiveFlightsPanel batches={batches} activeDrones={activeDrones} onRemoveBatch={handleRemoveBatch} />
                </div>

                <div style={styles.mapArea}>
                    <MapView
                        batches={batches}
                        activeDrones={activeDrones}
                        weatherEnabled={weatherEnabled}
                    />

                </div>

                <div style={styles.sidebar}>
                    <AlertsPanel alerts={alerts} />
                    <PredictionsPanel activeDrones={activeDrones} predictions={null} />
                </div>
            </div>
        </div>
    );
};

const styles = {
    dashboard: {
        height: '100vh',
        display: 'flex',
        flexDirection: 'column',
        background: '#ECF0F1',
        fontFamily: '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif' },
    header: {
        background: 'linear-gradient(135deg, #ffffff 0%, #f0f0f0 100%)',
        padding: '16px 24px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center' },
    title: { margin: 0,
        fontSize: '24px',
        fontWeight: 'bold',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        WebkitBackgroundClip: 'text',
        WebkitTextFillColor: 'transparent' },
    headerControls: {
        display: 'flex',
        gap: '16px',
        alignItems: 'center' },
    toggleLabel: {
        display: 'flex',
        alignItems: 'center',
        gap: '8px',
        fontSize: '14px',
        cursor: 'pointer' },
    checkbox: {
        cursor: 'pointer' },
    clearButton: {
        background: '#E74C3C',
        color: 'white',
        border: 'none',
        borderRadius: '6px',
        padding: '8px 16px',
        fontSize: '14px',
        fontWeight: 'bold',
        cursor: 'pointer' },
    content: {
        flex: 1,
        display: 'grid',
        gridTemplateColumns: '350px 1fr 350px',
        gap: '16px',
        padding: '16px',
        overflow: 'hidden' },
    sidebar: {
        display: 'flex',
        flexDirection: 'column',
        gap: '16px',
        overflowY: 'auto',
        paddingRight: '8px' },
    mapArea: {
        height: '100%',
        minHeight: 0 }
};

export default Dashboard;