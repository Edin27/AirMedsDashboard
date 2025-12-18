import React, { useState, useEffect, useCallback, useRef } from 'react';
import MapView from './MapView';
import InputPanel from './InputPanel';
import ActiveFlightsPanel from './ActiveFlightsPanel';
import AlertsPanel from './AlertsPanel';
import CurrentStatusPanel from './CurrentStatusPanel';
import apiService from '../services/apiService';
import {DroneAnimator} from '../utils/droneAnimator';
import weatherService from "../services/weatherService";
import {WEATHER_THRESHOLD} from "../utils/constants";


const Dashboard = () => {
    //batches is the current delivery batch; setBatches is a function to add new batch
    const [batches, setBatches] = useState([]);
    const [activeDrones, setActiveDrones] = useState([]);
    const [animators, setAnimators] = useState({});
    const [alerts, setAlerts] = useState([]);
    const [isProcessing, setIsProcessing] = useState(false);
    const [weatherEnabled, setWeatherEnabled] = useState(false);
    const [nextBatchId, setNextBatchId] = useState(1);
    const [activeDroneIds, setActiveDroneIds] = useState(new Set());
    const [queuedBatches, setQueuedBatches] = useState([]);
    const [batchDroneStatus, setBatchDroneStatus] = useState({});
    const activeDronesRef = useRef([]);
    const [allDrones, setAllDrones] = useState([]);
    const [availableDrones, setAvailableDrones] = useState([]);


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
        const batchDroneIds = batch.dronePaths.map(dp => dp.droneId);

        // Check which drones are busy
        const busyDrones = batchDroneIds.filter(id => activeDroneIds.has(id));
        const availableDrones = batchDroneIds.filter(id => !activeDroneIds.has(id));

        // Initialize batch status tracking
        const droneStatus = {};
        batchDroneIds.forEach(id => {
            droneStatus[id] = activeDroneIds.has(id) ? 'pending' : 'started';
        });

        setBatchDroneStatus(prev => ({
            ...prev,
            [batch.batchId]: droneStatus
        }));

        if (busyDrones.length > 0) {
            console.warn(`Batch ${batch.batchId}: Drones ${busyDrones.join(', ')} are busy`);
            console.log(`Batch ${batch.batchId}: Starting available drones ${availableDrones.join(', ')} immediately`);

            // Add to queue for pending drones
            setQueuedBatches(prev => [...prev, batch]);
        }

        // Start the available drones immediately
        if (availableDrones.length > 0) {
            startDronesForBatch(batch, availableDrones);
        }
    };

    const startDronesForBatch = (batch, droneIdsToStart) => {
        const newAnimators = {};

        console.log(`Starting drones ${droneIdsToStart.join(', ')} for batch ${batch.batchId}`);

        // Mark these drones as active
        setActiveDroneIds(prev => {
            const newSet = new Set(prev);
            droneIdsToStart.forEach(id => newSet.add(id));
            return newSet;
        });

        // Filter to only start the specified drones
        const dronesToAnimate = batch.dronePaths.filter(dp =>
            droneIdsToStart.includes(dp.droneId)
        );

        dronesToAnimate.forEach(dronePath => {
            const droneId = `${batch.batchId}-${dronePath.droneId}`;

            // Build flight path (your existing code)
            const fullFlightPath = [];
            dronePath.deliveries?.forEach((delivery) => {
                const isReturnTrip = delivery.deliveryId === null;
                delivery.flightPath?.forEach((coord) => {
                    if (coord && typeof coord.lat === 'number' && typeof coord.lng === 'number') {
                        fullFlightPath.push({
                            lat: Number(coord.lat),
                            lng: Number(coord.lng),
                            isReturn: isReturnTrip
                        });
                    }
                });
            });

            if (fullFlightPath.length === 0) return;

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

            // Create animator
            const animator = new DroneAnimator(
                droneId,
                fullFlightPath,
                (posUpdate) => handleDronePositionUpdate(posUpdate)
            );

            animator.onComplete = () => {
                console.log(`Drone ${dronePath.droneId} finished batch ${batch.batchId}`);

                // Mark drone as available
                setActiveDroneIds(prev => {
                    const newSet = new Set(prev);
                    newSet.delete(dronePath.droneId);
                    return newSet;
                });

                // Check if this drone can start pending batches
                checkQueuedBatchesForDrone(dronePath.droneId);

                handleDroneComplete(droneId);
            };

            newAnimators[droneId] = animator;

            setTimeout(() => {
                animator.start();
            }, 500);
        });

        setAnimators(prev => ({ ...prev, ...newAnimators }));
    };

    const checkQueuedBatchesForDrone = (freedDroneId) => {
        console.log(`Checking queued batches for freed Drone ${freedDroneId}`);

        // Use functional updates to get current state
        setBatchDroneStatus(currentBatchStatus => {
            setQueuedBatches(currentQueue => {
                const stillQueued = [];

                for (const batch of currentQueue) {
                    const batchDroneIds = batch.dronePaths.map(dp => dp.droneId);

                    // Does this batch need the freed drone?
                    if (!batchDroneIds.includes(freedDroneId)) {
                        stillQueued.push(batch);
                        continue;
                    }

                    // Check if this drone has already started this batch (using current state)
                    const status = currentBatchStatus[batch.batchId]?.[freedDroneId];
                    if (status === 'started') {
                        console.log(`Drone ${freedDroneId} already started Batch ${batch.batchId}`);
                        stillQueued.push(batch);
                        continue;
                    }

                    // Start only this drone for this batch
                    console.log(`Starting Drone ${freedDroneId} for queued Batch ${batch.batchId}`);
                    startDronesForBatch(batch, [freedDroneId]);

                    // Update status (will happen in next render)
                    setBatchDroneStatus(prevStatus => ({
                        ...prevStatus,
                        [batch.batchId]: {
                            ...prevStatus[batch.batchId],
                            [freedDroneId]: 'started'
                        }
                    }));

                    // Check if all drones have now started
                    const updatedStatus = {
                        ...currentBatchStatus[batch.batchId],
                        [freedDroneId]: 'started'
                    };

                    const allStarted = batchDroneIds.every(id =>
                        updatedStatus[id] === 'started'
                    );

                    if (!allStarted) {
                        // Keep in queue for other pending drones
                        console.log(`Batch ${batch.batchId} still has pending drones:`,
                            batchDroneIds.filter(id => updatedStatus[id] !== 'started'));
                        stillQueued.push(batch);
                    } else {
                        console.log(`All drones started for Batch ${batch.batchId}`);
                        // Batch complete, don't add to stillQueued
                    }
                }

                return stillQueued;
            });

            return currentBatchStatus; // Return unchanged
        });
    };




    //useCallback cache the result of a function so that it does not need to be recalculated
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

        // mark as completed to show the checkmark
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

        //remove from activeDrones to show as available
        setTimeout(() => {
            setActiveDrones(prev =>
                prev.filter(drone => drone.droneId !== droneId)
            );
        }, 2000);// 2 sec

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
        setAlerts(prev => [alert, ...prev]);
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
        activeDronesRef.current = activeDrones;
    }, [activeDrones]);

    // Fetch all drones
    useEffect(() => {
        const fetchDrones = async () => {
            try {
                const response = await apiService.getAllDrones();
                setAllDrones(response);
            } catch (error) {
                console.error('Failed to fetch drones:', error);
            }
        };

        fetchDrones();
    }, []);

    // Update available drones whenever activeDroneIds changes
    useEffect(() => {
        const available = allDrones.filter(drone =>
            !activeDroneIds.has(drone.id)
        );
        setAvailableDrones(available);
    }, [allDrones, activeDroneIds]);


    useEffect(() => {
        return () => {
            Object.values(animators).forEach(animator => animator.stop());
        };
    }, []);


    // Weather hazard alerts for active drones
    useEffect(() => {

        const checkDroneWeather = async () => {
            const drones = activeDronesRef.current;
            if (drones.length === 0) return;

            const positions = drones.map(d => ({
                droneId: d.droneId,
                lat: d.position.lat,
                lng: d.position.lng
            }));

            const reports = await weatherService.getWeatherForDrones(positions);

            reports.forEach(w => {
                console.log("Weather report:", w);

                //const WIND_THRESHOLD_MPH = 19;
                //const PRECIPITATION_THRESHOLD_MM = 0;

                if (w.wind >= WEATHER_THRESHOLD.windThresholdMph) {
                    addAlert({
                        severity: "warning",
                        title: "Strong Wind Hazard",
                        message: `Drone ${w.droneId} in ${w.wind.toFixed(1)} mph wind`,
                        timestamp: new Date()
                    });
                }

                if (w.rain > WEATHER_THRESHOLD.precipitationThresholdMm) {
                    addAlert({
                        severity: "warning",
                        title: "Precipitation Hazard",
                        message: `Drone ${w.droneId} in ${w.rain.toFixed(1)} mm precipitation`,
                        timestamp: new Date()
                    });
                }
            });
        };

        const id = setInterval(checkDroneWeather, 10000); // run every 10s during flight
        return () => clearInterval(id);

    }, []);

    
    return (
        <div style={styles.dashboard}>
            <header style={styles.header}>
                <h1 style={styles.title}>AirMeds Dashboard</h1>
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
                    <AlertsPanel alerts={alerts} onDismissAlert={(index) => {
                        setAlerts(prev => prev.filter((_, i) => i !== index));
                    }}/>
                    <CurrentStatusPanel
                        activeDrones={activeDrones}
                        availableDrones={availableDrones}
                        predictions={null} />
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
        gap: '0px',
        overflowY: 'auto',
        paddingRight: '8px' },
    mapArea: {
        height: '100%',
        minHeight: 0 }
};

export default Dashboard;