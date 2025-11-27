import React from 'react';

/**
 * AlertsPanel - Displays system alerts and warnings
 * Extension point for automatic alert generation
 */
const AlertsPanel = ({ alerts, onDismissAlert }) => {
    if (!alerts || alerts.length === 0) {
        return (
            <div style={styles.panel}>
                <h3 style={styles.header}>Alerts</h3>
                <div style={styles.noAlerts}>
                    <span style={{ fontSize: '24px' }}>✅</span>
                    <p>No active alerts</p>
                </div>
            </div>
        );
    }

    return (
        <div style={styles.panel}>
            <h3 style={styles.header}>
                Alerts <span style={styles.badge}>{alerts.length}</span>
            </h3>
            <div style={styles.alertsList}>
                {alerts.map((alert, index) => (
                    <div key={index} style={{
                        ...styles.alert,
                        ...styles[`alert_${alert.severity}`]
                    }}>
                        <div style={styles.alertIcon}>
                            {getAlertIcon(alert.severity)}
                        </div>
                        <div style={styles.alertContent}>
                            <div style={styles.alertTitle}>{alert.title}</div>
                            <div style={styles.alertMessage}>{alert.message}</div>
                            <div style={styles.alertTime}>
                                {new Date(alert.timestamp).toLocaleTimeString()}
                            </div>
                        </div>
                        <button
                            onClick = {()=> onDismissAlert(index)}
                            style = {styles.dismissButton}
                            >
                            ×
                    </button>
                    </div>
                ))}
            </div>
        </div>
    );
};

/**
 * Get icon for alert severity
 */
function getAlertIcon(severity) {
    const icons = {
        critical: '🚨',
        warning: '⚠️',
        info: 'ℹ️'
    };
    return icons[severity] || 'ℹ️';
}

/**
 * 🔮 FUTURE: Alert generation logic
 *
 * Call these functions from your monitoring loop to generate alerts:
 * - checkWeatherHazards(drone, weather)
 * - checkDelayThreshold(drone, eta)
 * - checkBatteryLevel(drone)
 * - checkRestrictedZoneProximity(drone, zones)
 */

export function generateWeatherAlert(droneId, weatherCondition) {
    return {
        severity: 'warning',
        title: `Weather hazard detected`,
        message: `Drone ${droneId} entering ${weatherCondition} zone`,
        timestamp: new Date(),
        droneId
    };
}

export function generateDelayAlert(droneId, expectedMinutes, actualMinutes) {
    const delay = actualMinutes - expectedMinutes;
    return {
        severity: delay > 10 ? 'critical' : 'warning',
        title: `Delivery delay`,
        message: `Drone ${droneId} delayed by ${delay} minutes`,
        timestamp: new Date(),
        droneId
    };
}

export function generateAvailabilityAlert(droneId, availableAt) {
    return {
        severity: 'info',
        title: `Drone becoming available`,
        message: `Drone ${droneId} will be available at ${availableAt.toLocaleTimeString()}`,
        timestamp: new Date(),
        droneId
    };
}

const styles = {
    panel: {
        background: 'white',
        borderRadius: '8px',
        padding: '16px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        marginBottom: '16px',
        maxHeight: '400px',
        overflow: 'hidden',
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
        background: '#E74C3C',
        color: 'white',
        borderRadius: '12px',
        padding: '2px 8px',
        fontSize: '12px',
        fontWeight: 'bold'
    },
    noAlerts: {
        textAlign: 'center',
        padding: '32px 16px',
        color: '#95A5A6'
    },
    alertsList: {
        display: 'flex',
        flexDirection: 'column',
        gap: '12px',
        overflowY: 'auto',
        flex: 1
    },
    alert: {
        display: 'flex',
        gap: '12px',
        padding: '12px',
        borderRadius: '6px',
        border: '1px solid',
        alignItems: 'flex-start'
    },
    alert_critical: {
        background: '#FADBD8',
        borderColor: '#E74C3C'
    },
    alert_warning: {
        background: '#FCF3CF',
        borderColor: '#F39C12'
    },
    alert_info: {
        background: '#D6EAF8',
        borderColor: '#3498DB'
    },
    alertIcon: {
        fontSize: '24px',
        lineHeight: 1
    },
    alertContent: {
        flex: 1
    },
    alertTitle: {
        fontWeight: 'bold',
        marginBottom: '4px',
        fontSize: '14px'
    },
    alertMessage: {
        fontSize: '13px',
        color: '#555',
        marginBottom: '4px'
    },
    alertTime: {
        fontSize: '11px',
        color: '#999'
    },
    dismissButton:{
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
    }
};

export default AlertsPanel;
