package io.kontur.isochrone.domain.typehandler;

import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

/**
 * Converts Array of UUID to and from DB representation.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@MappedTypes(List.class)
@MappedJdbcTypes(JdbcType.ARRAY)
public class UUIDArrayTypeHandler extends BaseTypeHandler<List<UUID>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<UUID> parameter, JdbcType jdbcType) throws SQLException {
        ps.setObject(i, ps.getConnection().createArrayOf("UUID", parameter.toArray()));
    }

    @Override
    public List<UUID> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        List<UUID> result = null;
        Array a = rs.getArray(columnName);
        if (a != null) {
            UUID[] arr = (UUID[]) a.getArray();
            result = Arrays.asList(arr);
        }
        return result;
    }

    @Override
    public List<UUID> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        List<UUID> result = null;
        Array a = rs.getArray(columnIndex);
        if (a != null) {
            UUID[] arr = (UUID[]) a.getArray();
            result = Arrays.asList(arr);
        }
        return result;
    }

    @Override
    public List<UUID> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        List<UUID> result = null;
        Array a = cs.getArray(columnIndex);
        if (a != null) {
            UUID[] arr = (UUID[]) a.getArray();
            result = Arrays.asList(arr);
        }
        return result;
    }

}
