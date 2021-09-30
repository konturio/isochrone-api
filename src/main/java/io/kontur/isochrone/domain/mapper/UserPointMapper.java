package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.enums.OsrmProfile;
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
        " (geom, profile, minutes, reversed) values ('SRID=4326;${geom}'::geometry, '${profile}', ${minutes}, ${reversed}) " +
        "on conflict do nothing ")
    void createOrGetByParams(String geom, OsrmProfile profile, int minutes, boolean reversed);

    /**
     * Retrieves point with the same coordinates
     *
     * @param geom WKT POINT geometry
     */
    @Select("select id, reversed, profile::text as osrmProfile, minutes, ST_AsText(geom) as geom, is_calculated as isCalculated from user_points " +
            "where ST_EQUALS(geom, 'SRID=4326;${geom}'::geometry) and profile = '${profile}' and minutes = ${minutes} and reversed = ${reversed}") //todo include where minutes > ${minutes}
    UserPoint getByParams(String geom, OsrmProfile profile, int minutes, boolean reversed);


    /**
     * Retrieves point and locks it for update operation
     *
     * @param id point id
     */
    @Select("select id, reversed, profile::text as osrmProfile, minutes, ST_AsText(geom) as geom, is_calculated as isCalculated from user_points " +
            "where id = #{id} and is_calculated = false FOR UPDATE SKIP LOCKED")
    UserPoint getForUpdate(UUID id);

    /**
     * Starts spanning tree calculation
     *
     * @param id user point id
     */
    @Insert("insert into spanning_tree (point_id, geom) " +
            "select id, time_annotated_spanning_tree(geom, 1.4, ${timeLimit}) from user_points where id = #{id}")  //todo use new params //todo replace with new tree SP
    void generateSpanningTree(@Param("id") UUID id, @Param("timeLimit") Integer timeLimit,
                              @Param("reversed") boolean reversed, @Param("osrmProfile") OsrmProfile osrmProfile);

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
            "                                      'SRID=4326;${point}' :: geometry)" +
            "                    and u.profile = '${osrmProfile}'" +
            "                    and u.minutes = ${minutes}" +
            "                    and u.reversed = ${reversed}" +
            ") as t) as dp) as g")
    Object generateWKB(@Param("point") String point, @Param("reversed") boolean reversed,
                       @Param("osrmProfile") OsrmProfile osrmProfile, @Param("minutes") int minutes);
}
