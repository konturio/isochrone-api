package io.kontur.isochrone.domain.typehandler;

import io.kontur.isochrone.domain.enums.IsoMode;
import org.apache.ibatis.type.*;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(IsoMode.class)
@MappedJdbcTypes(JdbcType.OTHER)
public class IsoModeTypeHandler extends BaseTypeHandler<IsoMode> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, IsoMode parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.toString());
    }

    @Override
    public IsoMode getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return IsoMode.fromString(rs.getString(columnName));
    }

    @Override
    public IsoMode getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return IsoMode.fromString(rs.getString(columnIndex));
    }

    @Override
    public IsoMode getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return IsoMode.fromString(cs.getString(columnIndex));
    }
}
