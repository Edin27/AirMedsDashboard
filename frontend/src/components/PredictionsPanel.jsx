import React from 'react';

/**
 * PredictionsPanel
 * Placeholder for ETA and availability predictions
 */
const PredictionsPanel = ({ activeDrones, predictions }) => {
    return (
        <div style={styles.panel}>
            <h3 style={styles.header}>Current Status</h3>

            {/* ETA Section */}
            <div style={styles.section}>
                <h4 style={styles.sectionTitle}>Estimated Arrivals</h4>
                {activeDrones && activeDrones.length > 0 ? (
                    <div style={styles.list}>
                        {activeDrones.map(drone => (
                            <div key={drone.droneId} style={styles.item}>
                                <div style={styles.itemHeader}>
                                    <span style={styles.droneLabel}>Drone {drone.droneId}</span>
                                    <span style={styles.statusBadge}>{drone.status}</span>
                                </div>
                                <div style={styles.itemContent}>
                                    <div style={styles.progressBar}>
                                        <div style={{
                                            ...styles.progressFill,
                                            width: `${drone.progress}%`
                                        }} />
                                    </div>
                                    <div style={styles.itemDetails}>
                                        {/* 🔮 FUTURE: Show actual ETA calculation */}
                                        <span>Progress: {Math.round(drone.progress)}%</span>
                                        {/* <span>ETA: {predictions?.eta || 'Calculating...'}</span> */}
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                ) : (
                    <p style={styles.emptyState}>No active flights</p>
                )}
            </div>

            {/* TODO: Availability Section */}
            <div style={styles.section}>
                <h4 style={styles.sectionTitle}>Drone Availability</h4>
                <p style={styles.emptyState}>
                    {/* TODO: Show when each drone will be available for next dispatch */}
                    Coming soon...
                </p>
            </div>
        </div>
    );
};

const styles = {
    panel: {
        background: 'white',
        borderRadius: '8px',
        padding: '16px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        marginBottom: '16px',
        maxHeight: '600px',
        display: 'flex',
        flexDirection: 'column',
        overflowY: 'auto'
    },
    header: {
        margin: '0 0 16px 0',
        fontSize: '18px',
        fontWeight: 'bold'
    },
    section: {
        marginBottom: '20px'
    },
    sectionTitle: {
        margin: '0 0 12px 0',
        fontSize: '14px',
        fontWeight: '600',
        color: '#555'
    },
    list: {
        display: 'flex',
        flexDirection: 'column',
        gap: '12px',
        overflowY: 'auto',
        flex: 1
    },
    item: {
        background: '#F8F9FA',
        borderRadius: '6px',
        padding: '12px',
        border: '1px solid #E0E0E0'
    },
    itemHeader: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: '8px'
    },
    droneLabel: {
        fontWeight: 'bold',
        fontSize: '14px'
    },
    statusBadge: {
        background: '#3498DB',
        color: 'white',
        padding: '2px 8px',
        borderRadius: '4px',
        fontSize: '11px',
        fontWeight: 'bold'
    },
    itemContent: {
        display: 'flex',
        flexDirection: 'column',
        gap: '8px'
    },
    progressBar: {
        height: '8px',
        background: '#E0E0E0',
        borderRadius: '4px',
        overflow: 'hidden'
    },
    progressFill: {
        height: '100%',
        background: 'linear-gradient(90deg, #3498DB, #2ECC71)',
        transition: 'width 0.3s ease'
    },
    itemDetails: {
        display: 'flex',
        justifyContent: 'space-between',
        fontSize: '12px',
        color: '#666'
    },
    emptyState: {
        textAlign: 'center',
        color: '#95A5A6',
        padding: '16px',
        fontSize: '13px'
    }
};

export default PredictionsPanel;