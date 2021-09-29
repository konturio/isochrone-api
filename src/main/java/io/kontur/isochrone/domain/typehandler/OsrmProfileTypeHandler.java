package io.kontur.isochrone.domain.typehandler;

import io.kontur.isochrone.domain.enums.OsrmProfile;
import org.apache.ibatis.type.*;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(OsrmProfile.class)
@MappedJdbcTypes(JdbcType.OTHER)
public class OsrmProfileTypeHandler extends BaseTypeHandler<OsrmProfile> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, OsrmProfile parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.toString());
    }

    @Override
    public OsrmProfile getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return OsrmProfile.fromString(rs.getString(columnName));
    }

    @Override
    public OsrmProfile getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return OsrmProfile.fromString(rs.getString(columnIndex));
    }

    @Override
    public OsrmProfile getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return OsrmProfile.fromString(cs.getString(columnIndex));
    }
}
