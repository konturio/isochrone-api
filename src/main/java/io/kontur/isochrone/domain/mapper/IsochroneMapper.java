package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.domain.Tile;
import org.apache.ibatis.annotations.*;

import java.util.UUID;

/**
 * Provides methods for interaction with isochrone-related data.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Mapper
public interface IsochroneMapper {

    /**
     * Inserts new isochrone
     *
     * @param isochrone isochrone to create
     * @return UUID of newly created isochrone
     */
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("<script>" +
            "insert into isochrones (points, shape) values ('SRID=4326;${points}'::geometry, " +
            "<choose>" +
            "<when test='!(shape == null or shape == \"\")'>" +
            "'SRID=4326;${shape}'::geometry" +
            "</when>" +
            "<otherwise>" +
            "null " +
            "</otherwise>" +
            "</choose>" +
            ")" +
            "</script>")
    void create(Isochrone isochrone);

    /**
     * Returns isochrone by its id
     *
     * @param id isochrone id
     * @return selected isochrone object
     */
    @Select("select id, is_calculated as isCalculated, ST_AsText(points) as points, ST_AsText(shape) as shape from isochrones where id = #{id}")
    Isochrone getById(UUID id);

    /**
     * Returns isochrone with the same geometry and shape
     *
     * @param points Point or Multipoint WKT geometry
     * @param shape  border shape
     * @return selected isochrone object
     */
    @Select("<script>" +
            "select id, is_calculated as isCalculated, ST_AsText(points) as points, ST_AsText(shape) as shape from isochrones " +
            "where ST_EQUALS(points, 'SRID=4326;${points}'::geometry)" +
            "<if test='!(shape == null or shape == \"\")'>" +
            " and ST_EQUALS(shape, 'SRID=4326;${shape}'::geometry) " +
            "</if>" +
            "</script>")
    Isochrone getByGeometries(@Param("points") String points, @Param("shape") String shape);

    /**
     * Starts isochrone calculation
     *
     * @param id isochrone id
     */
    @Insert("insert into isochrone_areas (isochrone_id, min, geom) " +
            "select #{id}, min, geom from " +
            "(" +
            "  select array_agg(up.id) as ids " +
            "  from user_points up, isochrones i " +
            "  where i.id = #{id} and ST_Contains(i.points, up.geom)" +
            ") as p, " +
            "calculate_isochrones_dumppoints(p.ids, 50);")
    void calculateIsochrones(UUID id);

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
    @Select("SELECT ST_AsMVT(q, 'isochrone') as data from (SELECT ST_AsMVTGeom(ST_Force2D(ST_Transform(geom, 3857)), TileBBox(#{zoom}, #{x} ,#{y})) as g, min FROM isochrone_areas where isochrone_id = #{id}::uuid) as q")
    Tile getTileById(
            @Param("id") String id,
            @Param("zoom") Integer zoom,
            @Param("x") Integer x,
            @Param("y") Integer y
    );
    
    /**
     * Fetches isochrones in GeoJSON format.
     *
     * @param id id of an isochrones set
     * @return tile in MVT format
     */
    @Select("select row_to_json(fc) " +
        "from (" +
        "    select " +
        "        'FeatureCollection' as \"type\", " +
        "        array_to_json(array_agg(f)) as \"features\" " +
        "    from (" +
        "        select " +
        "            'Feature' as \"type\", " +
        "            ST_AsGeoJSON(ST_Transform(geom, 4326), 6)::json as \"geometry\", " +
        "            (" +
        "                select json_strip_nulls(row_to_json(t)) " +
        "                from (" +
        "                    select min" +
        "                ) t" +
        "            ) as \"properties\" " +
        "        from isochrone_areas " +
        "        where isochrone_id = #{id}::uuid " +
        "        order by min" +
        "    ) as f" +
        ") as fc") 
    String getGeojsonById(
            @Param("id") String id
    );
}
