package io.kontur.isochrone.domain;

import io.kontur.isochrone.domain.enums.OsrmProfile;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.AutomapConstructor;

import java.util.UUID;

/**
 * Isochrone entity representation
 */
@Data
@RequiredArgsConstructor //though it's included into @Data, its not generated because an (AllArgsConstructor) exists
public class Isochrone {
    private final UUID id;
    private final boolean reversed;
    private final OsrmProfile osrmProfile;

    private boolean isCalculated;
    private String points;
    private String shape;

    @AutomapConstructor //required for myBatis

    public Isochrone(UUID id, boolean reversed, OsrmProfile osrmProfile,
                     boolean isCalculated, String points, String shape) {
        this.id = id;
        this.reversed = reversed;
        this.osrmProfile = osrmProfile;
        this.isCalculated = isCalculated;
        this.points = points;
        this.shape = shape;
    }
}
