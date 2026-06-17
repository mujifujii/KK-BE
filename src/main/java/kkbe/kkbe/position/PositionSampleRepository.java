package kkbe.kkbe.position;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring-Data-Repository für die Positions-Historie.
 */
public interface PositionSampleRepository extends JpaRepository<PositionSampleEntity, Long> {
}
