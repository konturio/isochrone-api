package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.UserPoint;
import org.apache.ibatis.annotations.*;

import java.util.UUID;

/**
 * Provides methods for interaction with user points.
 */
@Mapper
public interface UserPointMapper {

    /**
     * Safely creates new user_point ("on conflict do nothing")
     *
     * @param geom WKT POINT geometry
     */
    @Options(useGeneratedKeys = true, keyColumn = "id")
    @Insert("insert into user_points" +
        " (geom) values ('SRID=4326;${geom}'::geometry) " +
        "on conflict do nothing ")
    void createOrGetByGeometry(String geom);

    /**
     * Retrieves point with the same coordinates
     *
     * @param geom WKT POINT geometry
     */
    @Select("select id, is_calculated as isCalculated, ST_AsText(geom) as geom from user_points " +
            "where ST_EQUALS(geom, 'SRID=4326;${value}'::geometry)")
    UserPoint getByGeometry(String geom);


    /**
     * Retrieves point and locks it for update operation
     *
     * @param id point id
     */
    @Select("select id, is_calculated as isCalculated, ST_AsText(geom) as geom from user_points " +
            "where id = #{id} and is_calculated = false FOR UPDATE SKIP LOCKED")
    UserPoint getForUpdate(UUID id);

    /**
     * Starts spanning tree calculation
     *
     * @param id user point id
     */
    @Insert("insert into spanning_tree (point_id, geom) " +
            "select id, time_annotated_spanning_tree(geom, 1.4, ${timeLimit}) from user_points where id = #{id}")
    void generateSpanningTree(@Param("id") UUID id, @Param("timeLimit") Integer timeLimit);

    /**
     * Marks point as calculated
     *
     * @param id user point id
     */
    @Update("UPDATE user_points SET is_calculated = true WHERE id = #{id}")
    void markPointCalculated(UUID id);

    /**
     * Returns wkb spanning tree points as WKB binary format
     *
     * @param point point to generate
     * @return WKB
     */
    @Select("select ST_AsBinary(ST_Collect(geom)) " +
            "from (select distinct (dp.geom).geom " +
            "      from (select ST_DumpPoints(geom) geom " +
            "            from (select s.geom " +
            "                  from spanning_tree s, " +
            "                       user_points u " +
            "                  where s.point_id = u.id " +
            "                    and st_intersects(u.geom, " +
            "                                      'SRID=4326;${point}' :: geometry)) as t) as dp) as g")
    Object generateWKB(@Param("point") String point);
}
