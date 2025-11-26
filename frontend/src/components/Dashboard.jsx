import React, { useState, useEffect, useCallback } from 'react';
import MapView from './MapView';
import InputPanel from './InputPanel';
import ActiveFlightsPanel from './ActiveFlightsPanels';
import AlertsPanel from './AlertsPanel';
import PredictionsPanel from './PredictionsPanel';
import apiService from '../services/apiService';
import { DroneAnimator } from '../utils/droneAnimator';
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
                    <MapView batches={batches} activeDrones={activeDrones} weatherEnabled={weatherEnabled} />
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
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        color: 'white',
        padding: '16px 24px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center' },
    title: { margin: 0,
        fontSize: '24px',
        fontWeight: 'bold' },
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