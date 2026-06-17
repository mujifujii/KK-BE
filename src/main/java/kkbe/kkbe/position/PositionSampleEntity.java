package kkbe.kkbe.position;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Eine gespeicherte Positions-Momentaufnahme eines Watchers (Bewegungs-Historie).
 */
@Entity
@Table(name = "position_samples")
public class PositionSampleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "watcher_id", nullable = false)
    private String watcherId;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private String status;

    @Column(name = "recorded_at", nullable = false)
    private long recordedAt;

    protected PositionSampleEntity() {
        // für JPA
    }

    public PositionSampleEntity(String watcherId, double latitude, double longitude, String status, long recordedAt) {
        this.watcherId = watcherId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public String getWatcherId() {
        return watcherId;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getStatus() {
        return status;
    }

    public long getRecordedAt() {
        return recordedAt;
    }
}
