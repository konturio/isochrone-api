package io.kontur.isochrone.utils;

import org.apache.commons.lang3.StringUtils;
import org.postgresql.core.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

public class Encoding {

    private static final Logger LOG = LoggerFactory.getLogger(Encoding.class);

    public static String encodeSql(String points) {
        try {
            return StringUtils.isBlank(points) ? "" : Utils.escapeLiteral(null, points, false).toString();
        } catch (SQLException e) {
            LOG.debug(e.getMessage(), e);
            return "";
        }
    }

}
