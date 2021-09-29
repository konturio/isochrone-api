package io.kontur.isochrone.domain;

import io.kontur.isochrone.domain.enums.OsrmProfile;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.AutomapConstructor;

import java.util.UUID;

/**
 * User point entity representation
 */
@Data
@RequiredArgsConstructor //though it's included into @Data, its not generated because an (AllArgsConstructor) exists
public class UserPoint {
    private final UUID id;
    private final boolean reversed;
    private final OsrmProfile osrmProfile;
    private final int minutes;
    private final String geom;

    private boolean isCalculated;

    @AutomapConstructor //required for myBatis

    public UserPoint(UUID id, boolean reversed,
                     OsrmProfile osrmProfile, int minutes,
                     String geom, boolean isCalculated) {
        this.id = id;
        this.reversed = reversed;
        this.osrmProfile = osrmProfile;
        this.minutes = minutes;
        this.geom = geom;
        this.isCalculated = isCalculated;
    }
}
