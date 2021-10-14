package io.kontur.isochrone.domain.typehandler;

import io.kontur.isochrone.domain.enums.IsochroneProfile;
import org.apache.ibatis.type.*;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(IsochroneProfile.class)
@MappedJdbcTypes(JdbcType.OTHER)
public class IsochroneProfileTypeHandler extends BaseTypeHandler<IsochroneProfile> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, IsochroneProfile parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.toString());
    }

    @Override
    public IsochroneProfile getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return IsochroneProfile.fromString(rs.getString(columnName));
    }

    @Override
    public IsochroneProfile getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return IsochroneProfile.fromString(rs.getString(columnIndex));
    }

    @Override
    public IsochroneProfile getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return IsochroneProfile.fromString(cs.getString(columnIndex));
    }
}
