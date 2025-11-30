import React from 'react';
import { PATH_CONFIG } from '../utils/constants';

/**
 * ActiveFlightsPanel
 * Shows all active flight batches and their status
 */
const ActiveFlightsPanel = ({ batches, activeDrones, onRemoveBatch }) => {
    return (
        <div style={styles.panel}>
            <h3 style={styles.header}>
                Active Flights
                <span style={styles.badge}>{batches.length}</span>
            </h3>

            {batches.length === 0 ? (
                <div style={styles.emptyState}>
                    <p>No active flights</p>
                    <p style={{ fontSize: '12px', color: '#999' }}>
                        Add a batch of medical dispatches to begin
                    </p>
                </div>
            ) : (
                <div style={styles.batchList}>
                    {batches.map((batch, index) => {
                        const batchColor = PATH_CONFIG.colors[index % PATH_CONFIG.colors.length];
                        const batchDrones = activeDrones.filter(d => d.batchId === batch.batchId);

                        return (
                            <div key={batch.batchId} style={styles.batchCard}>
                                <div style={styles.batchHeader}>
                                    <div style={styles.batchTitle}>
                                        <div style={{
                                            ...styles.colorIndicator,
                                            background: batchColor
                                        }} />
                                        <span>Batch {batch.batchId}</span>
                                    </div>
                                    <button
                                        onClick={() => onRemoveBatch(batch.batchId)}
                                        style={styles.removeButton}
                                        title="Remove batch"
                                    >
                                        ×
                                    </button>
                                </div>

                                <div style={styles.batchInfo}>
                                    <div style={styles.infoRow}>
                                        <span style={styles.infoLabel}>Drones:</span>
                                        <span style={styles.infoValue}>
                      {batch.dronePaths?.length || 0}
                    </span>
                                    </div>
                                    <div style={styles.infoRow}>
                                        <span style={styles.infoLabel}>Deliveries:</span>
                                        <span style={styles.infoValue}>
                      {batch.dronePaths?.reduce((sum, dp) =>
                          sum + (dp.deliveries?.length || 0), 0) || 0}
                    </span>
                                    </div>
                                    <div style={styles.infoRow}>
                                        <span style={styles.infoLabel}>Total Cost:</span>
                                        <span style={styles.infoValue}>
                      {batch.totalCost?.toFixed(2) || 'N/A'}
                    </span>
                                    </div>
                                    <div style={styles.infoRow}>
                                        <span style={styles.infoLabel}>Total Moves:</span>
                                        <span style={styles.infoValue}>
                      {batch.totalMoves || 'N/A'}
                    </span>
                                    </div>
                                </div>

                                {/* Active drones in this batch */}
                                {batchDrones.length > 0 && (
                                    <div style={styles.dronesSection}>
                                        <div style={styles.dronesSectionTitle}>Active Drones:</div>
                                        {batchDrones.map(drone => (
                                            <div key={drone.droneId} style={styles.droneItem}>
                                                <span style={styles.droneId}>Drone {drone.droneId}</span>
                                                <span style={styles.droneStatus}>{drone.status}</span>
                                                <div style={styles.miniProgressBar}>
                                                    <div style={{
                                                        ...styles.miniProgressFill,
                                                        width: `${drone.progress}%`
                                                    }} />
                                                </div>
                                            </div>
                                        ))}
                                    </div>
                                )}

                                <div style={styles.timestamp}>
                                    Added: {new Date(batch.addedAt).toLocaleTimeString()}
                                </div>
                            </div>
                        );
                    })}
                </div>
            )}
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
        maxHeight: '500px',
        display: 'flex',
        flexDirection: 'column'
    },
    header: {
        margin: '0 0 16px 0',
        fontSize: '18px',
        fontWeight: 'bold',
        display: 'flex',
        alignItems: 'center',
        gap: '8px'
    },
    badge: {
        background: '#3498DB',
        color: 'white',
        borderRadius: '12px',
        padding: '2px 8px',
        fontSize: '12px',
        fontWeight: 'bold'
    },
    emptyState: {
        textAlign: 'center',
        padding: '32px 16px',
        color: '#95A5A6'
    },
    batchList: {
        display: 'flex',
        flexDirection: 'column',
        gap: '12px',
        overflowY: 'auto',
        flex: 1
    },
    batchCard: {
        background: '#F8F9FA',
        border: '1px solid #E0E0E0',
        borderRadius: '6px',
        padding: '12px',
    },
    batchHeader: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: '12px'
    },
    batchTitle: {
        display: 'flex',
        alignItems: 'center',
        gap: '8px',
        fontWeight: 'bold',
        fontSize: '15px'
    },
    colorIndicator: {
        width: '12px',
        height: '12px',
        borderRadius: '50%',
        border: '2px solid white',
        boxShadow: '0 0 3px rgba(0,0,0,0.3)'
    },
    removeButton: {
        background: '#E74C3C',
        color: 'white',
        border: 'none',
        borderRadius: '4px',
        width: '24px',
        height: '24px',
        cursor: 'pointer',
        fontSize: '18px',
        lineHeight: 1,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center'
    },
    batchInfo: {
        display: 'grid',
        gridTemplateColumns: '1fr 1fr',
        gap: '8px',
        marginBottom: '12px'
    },
    infoRow: {
        display: 'flex',
        justifyContent: 'space-between',
        fontSize: '13px'
    },
    infoLabel: {
        color: '#666',
        fontWeight: '500'
    },
    infoValue: {
        fontWeight: 'bold',
        color: '#333'
    },
    dronesSection: {
        marginTop: '12px',
        paddingTop: '12px',
        borderTop: '1px solid #DDD'
    },
    dronesSectionTitle: {
        fontSize: '12px',
        fontWeight: '600',
        color: '#666',
        marginBottom: '8px'
    },
    droneItem: {
        display: 'grid',
        gridTemplateColumns: '80px 80px 1fr',
        alignItems: 'center',
        gap: '8px',
        fontSize: '12px',
        marginBottom: '6px'
    },
    droneId: {
        fontWeight: '600'
    },
    droneStatus: {
        fontSize: '11px',
        color: '#666'
    },
    miniProgressBar: {
        height: '4px',
        background: '#E0E0E0',
        borderRadius: '2px'
    },
    miniProgressFill: {
        height: '100%',
        background: '#3498DB',
        transition: 'width 0.3s ease'
    },
    timestamp: {
        fontSize: '11px',
        color: '#999',
        marginTop: '8px',
        textAlign: 'right'
    }
};

export default ActiveFlightsPanel;
