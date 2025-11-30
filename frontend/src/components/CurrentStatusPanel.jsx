import React from 'react';

/**
 * CurrentStatusPanel
 * Placeholder for ETA and availability predictions
 */
const CurrentStatusPanel = ({ activeDrones, availableDrones}) => {
    return (
        <div style={styles.panel}>
            <h3 style={styles.header}>Current Status</h3>

            {/* Flight progress Section */}
            <div style={styles.section}>
                <h4 style={styles.sectionTitle}>Flight Progress</h4>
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
                                        {/* Show actual ETA calculation */}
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
            {/* Availability Section */}
            <div style={styles.section}>
                <h4 style={styles.sectionTitle}>Drone Availability</h4>
                <div style={styles.availabilitySection}>
                    {!availableDrones || availableDrones.length === 0 ? (
                        <p style={styles.emptyState}>All drones currently in use</p>
                    ) : (
                        availableDrones.map(drone => (
                            <div key={drone.id} style={styles.availableDroneCard}>
                                <div style={styles.droneHeader}>
                                    <span style={styles.droneName}>{drone.name || `Drone ${drone.id}`}</span>
                                    <span style={styles.availableBadge}>Available</span>
                                </div>
                                <div style={styles.droneDetails}>
                                    <div style={styles.detailRow}>
                                        <span>Capacity:</span>
                                        <span>{drone.capability?.capacity || 0}</span>
                                    </div>
                                    <div style={styles.detailRow}>
                                        <span>Max Moves:</span>
                                        <span>{drone.capability?.maxMoves || 0}</span>
                                    </div>
                                    <div style={styles.detailRow}>
                                        <span>Cost/Move:</span>
                                        <span>£{drone.capability?.costPerMove?.toFixed(2) || 0}</span>
                                    </div>
                                    <div style={styles.capabilityRow}>
                                        {drone.capability?.cooling && (
                                            <span style={styles.capabilityBadge}>❄️ Cooling</span>
                                        )}
                                        {drone.capability?.heating && (
                                            <span style={styles.capabilityBadge}>🔥 Heating</span>
                                        )}
                                    </div>
                                </div>
                            </div>
                        ))
                    )}
                </div>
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
    },
    availabilitySection: {
        display: 'flex',
        flexDirection: 'column',
        gap: '12px'
    },
    availableDroneCard: {
        background: '#F8F9FA',
        borderRadius: '6px',
        padding: '12px',
        border: '1px solid #E0E0E0'
    },
    droneHeader: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: '8px'
    },
    droneName: {
        fontWeight: 'bold',
        fontSize: '14px'
    },
    availableBadge: {
        background: '#27AE60',
        color: 'white',
        padding: '2px 8px',
        borderRadius: '4px',
        fontSize: '11px',
        fontWeight: 'bold'
    },
    droneDetails: {
        display: 'flex',
        flexDirection: 'column',
        gap: '6px',
        fontSize: '12px'
    },
    detailRow: {
        display: 'flex',
        justifyContent: 'space-between',
        color: '#555'
    },
    capabilityRow: {
        display: 'flex',
        gap: '4px',
        marginTop: '4px',
        flexWrap: 'wrap'
    },
    capabilityBadge: {
        display: 'inline-block',
        background: '#E3F2FD',
        color: '#1976D2',
        padding: '2px 6px',
        borderRadius: '3px',
        fontSize: '11px'
    }
};

export default CurrentStatusPanel;