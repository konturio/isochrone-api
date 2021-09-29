package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.IsochroneArea;
import io.kontur.isochrone.domain.enums.OsrmProfile;
import io.kontur.isochrone.domain.typehandler.OsrmProfileTypeHandler;
import io.kontur.isochrone.domain.typehandler.UUIDTypeHandler;
import io.kontur.isochrone.dto.IsochroneVoronoiDTO;
import io.kontur.isochrone.domain.Tile;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.BooleanTypeHandler;
import org.apache.ibatis.type.IntegerTypeHandler;
import org.apache.ibatis.type.StringTypeHandler;

import java.util.List;
import java.util.UUID;

/**
 * Provides methods for interaction with isochrone-related data.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Mapper
public interface IsochroneMapper {

    /**
     * Safely inserts new isochrone ("on conflict do nothing")
     *
     * @param points points
     * @param shape shape
     * @return UUID of newly created isochrone
     */
    @Options(useGeneratedKeys = true, keyColumn = "id")
    @Insert("<script>" +
            "insert into isochrones (points, shape, reversed, profile, minutes)" +
            " values ('SRID=4326;${points}'::geometry, " +
            "<choose>" +
            "<when test='!(shape == null or shape == \"\")'>" +
            "'SRID=4326;${shape}'::geometry" +
            "</when>" +
            "<otherwise>" +
            "null " +
            "</otherwise>" +
            "</choose>" +
            ", ${reversed}, '${osrmProfile}', ${minutes}) " +
            "on conflict do nothing " +
        "</script>")
    void createIfNotExists(String points, String shape, boolean reversed,
                           OsrmProfile osrmProfile, int minutes);

    /**
     * Returns isochrone by its id
     *
     * @param id isochrone id
     * @return selected isochrone object
     */
    @Select("select id, reversed, profile::text as osrmProfile, minutes, " +
            "is_calculated as isCalculated, ST_AsText(points) as points, ST_AsText(shape) as shape " +
            " from isochrones " +
            "where id = #{id}")
    Isochrone getById(UUID id);

    /**
     * Returns isochrone by its id
     *
     * @param id isochrone id
     * @return selected isochrone object
     */
    @Select("select id, ST_AsText(ST_MakeValid(ST_FORCE2D(geom))) as geom, min from isochrone_areas where isochrone_id = #{id}")
    List<IsochroneArea> getAreasById(UUID id);

    /**
     * Returns isochrone by its id and locks it for update
     *
     * @param id isochrone id
     * @return selected isochrone object
     */
    @Select("select id, reversed, profile::text as osrmProfile, minutes, " +
            "is_calculated as isCalculated, ST_AsText(points) as points, ST_AsText(shape) as shape " +
            " from isochrones " +
            "where id = #{id} and is_calculated = false FOR UPDATE SKIP LOCKED")
    Isochrone getForUpdate(UUID id);

    /**
     * Returns not calculated isochrones
     *
     * @return selected isochrone objects
     */
    @Select("select id, reversed, profile::text as osrmProfile, minutes, " +
            "is_calculated as isCalculated, ST_AsText(points) as points, ST_AsText(shape) as shape " +
            " from isochrones " +
            "where is_calculated = false")
    List<Isochrone> getNotCalculated();

    /**
     * Returns isochrone with the same geometry and shape
     *
     * @param points Point or Multipoint WKT geometry
     * @param shape  border shape
     * @return selected isochrone object
     */
    @Select("<script>" +
            "select id, reversed, profile::text as osrmProfile, minutes, " +
            "is_calculated as isCalculated, ST_AsText(points) as points, ST_AsText(shape) as shape " +
            " from isochrones " +
            "where ST_EQUALS(points, 'SRID=4326;${points}'::geometry)" +
            "<if test='!(shape == null or shape == \"\")'>" +
            " and ST_EQUALS(shape, 'SRID=4326;${shape}'::geometry) " +
            "</if> " +
            " and reversed = ${reversed} and minutes = ${minutes} and profile = '${osrmProfile}' " +
            "limit 1" +
            "</script>")
    Isochrone getByParams(@Param("points") String points, @Param("shape") String shape,
                          @Param("reversed") boolean reversed, @Param("osrmProfile") OsrmProfile osrmProfile,
                          @Param("minutes") int minutes);

    /**
     * Starts isochrone calculation
     *
     * @param id isochrone id
     */
    @Insert("insert into isochrone_areas (isochrone_id, min, geom) " + //todo call new SP here, it must support array of points as input
            //todo new fields
            "select #{id}, min, geom from " +
            "(" +
            "  select array_agg(up.id) as ids " +
            "  from user_points up, isochrones i " +
            "  where i.id = #{id} and ST_Contains(i.points, up.geom)" +
            ") as p, " +
            "calculate_isochrones_dumppoints(p.ids, 50, ${timeLimit}, ${interval});")
    void calculateIsochrones(@Param("id") UUID id, @Param("timeLimit") Integer timeLimit, @Param("interval") Integer interval);

    /**
     * Marks isochrone as calculated
     *
     * @param id isochrone id
     */
    @Update("UPDATE isochrones SET is_calculated = true WHERE id = #{id}")
    void markIsochroneCalculated(UUID id);

    /**
     * Fetches a tile in MVT format.
     *
     * @param id   id of an isochrones set
     * @param zoom zoom factor
     * @param x    index of the tile on the x axis
     * @param y    index of the tile on the y axis
     * @return tile in MVT format
     */
    @Select("with tile as materialized (select st_transform(TileBBox(#{zoom}, #{x} ,#{y}), 4326) as tile), voronoi as materialized (select ST_Intersection(ST_SetSRID(ST_Boundary(t.geom), 4326), tile.tile) as geom from isochrone_voronoi t, tile tile where t.isochrone_id = #{id} :: uuid and ST_INTERSECTS(ST_SetSRID(t.geom, 4326), tile.tile)), area as materialized (select ST_Intersection(ST_MakeValid(ST_Force2D(ST_SetSRID(a.geom, 4326))), tile.tile) as geom from isochrone_areas a, tile tile where a.isochrone_id = #{id} :: uuid and ST_INTERSECTS(a.geom, tile.tile)) select data1 || data2 as data from (select ST_AsMVT(q, 'isochrone') as data1 from (select ST_AsMVTGeom((ST_Dump(ST_Force2D(ST_Transform(geom, 3857)))).geom, TileBBox(#{zoom}, #{x}, #{y})) as g, min from isochrone_areas where isochrone_id = #{id} :: uuid) as q) as z, (select ST_AsMVT(y, 'split') as data2 from (select ST_AsMVTGeom((ST_Dump(ST_Force2D(ST_Transform(geom, 3857)))).geom, TileBBox(#{zoom}, #{x}, #{y})) as g from voronoi as z) as y) as r;")
    Tile getTileById( //todo anything here?
            @Param("id") String id,
            @Param("zoom") Integer zoom,
            @Param("x") Integer x,
            @Param("y") Integer y
    );

    /**
     * Starts voronoiPolygon calculation
     *
     * @param id isochrone id
     */
    @Insert("insert into isochrone_voronoi (isochrone_id, point_id, geom) " +
            "select #{id}, point_id, geom from closest_voronoi(#{id})")
    void generateVoronoiPolygons(UUID id);

    /**
     * Obtains polygon intersection between isochrones and voronoi area
     * @param id isochrone id
     */
    @Select("select ST_asText(ST_MakeValid(ST_Intersection(ST_MakeValid(ST_Force2D(ST_SetSRID(a.geom, 4326))), ST_SetSRID(t.geom, 4326)))) as geom, a.min, ST_asText(u.geom) as pointCoord " +
            "from isochrone_voronoi t, isochrone_areas a, user_points u " +
            "where t.isochrone_id = #{id}::uuid and t.isochrone_id = a.isochrone_id and t.point_id = u.id order by u.geom, a.min")
    List<IsochroneVoronoiDTO> getVoronoiIsochrone(UUID id);
}
