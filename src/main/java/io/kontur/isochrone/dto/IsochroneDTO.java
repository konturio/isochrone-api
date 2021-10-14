package io.kontur.isochrone.dto;

import io.kontur.isochrone.domain.enums.IsochroneProfile;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.locationtech.jts.io.WKTReader;

import java.util.List;
import java.util.UUID;

@Data
public class IsochroneDTO {
    private UUID id;
    private IsochroneProfile isochroneProfile = IsochroneProfile.CAR; //todo must be set by FE
    private Boolean reversed = false; //todo must be set by FE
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
        if (getReversed() == null) {
            throw new Exception("'reversed' param must be set!");
        }
        if (getIsochroneProfile() == null) {
            throw new Exception("'isochroneProfile' param must be set!");
        }
    }
}
