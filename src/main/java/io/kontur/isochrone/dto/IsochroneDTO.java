package io.kontur.isochrone.dto;

import io.kontur.isochrone.domain.enums.OsrmProfile;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.locationtech.jts.io.WKTReader;

import java.util.List;
import java.util.UUID;

@Data
public class IsochroneDTO {
    private UUID id;
    private OsrmProfile osrmProfile = OsrmProfile.FOOT; //todo must be set in constructor //todo final
    private Boolean reversed = false; //todo must be set in constructor //todo final
    private Integer minutes = 20; //todo must be set in constructor //todo final //isochroneTimeLimitSeconds was used previously (120min)
    private String points;
    private String shape;
    private List<Integer> steps;

    public void validateUserInput(WKTReader WKT_READER) throws Exception {

        //user input validation
        if (StringUtils.isNotBlank(getPoints())) {
            WKT_READER.read(getPoints());
        }
        if (StringUtils.isNotBlank(getShape())) {
            WKT_READER.read(getShape());
        }
        if (getMinutes() == null) {
            throw new Exception("'minutes' param must be set!");
        }
        if (getReversed() == null) {
            throw new Exception("'reversed' param must be set!");
        }
    }
}
