package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.CalculationQueueEntity;
import io.kontur.isochrone.domain.SpanningTreeEdge;
import io.kontur.isochrone.domain.UserPoint;
import org.apache.ibatis.annotations.*;

import java.util.*;

/**
 * Provides methods for interaction with user points.
 */
@Mapper
public interface UserPointMapper {

    /**
     * Creates an user point
     *
     * @param point user point with geometry in WKT format
     */
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into user_points (geom) values ('SRID=4326;${geom}'::geometry)")
    void create(UserPoint point);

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

    @Select("insert into osm_road_segments_calculation_queue (seg_id, node_from, node_to, seg_geom, seg_point, point_id) " +
            "select rs.seg_id, rs.node_from, rs.node_to, rs.seg_geom, ST_EndPoint(seg_geom) seg_point, up.id " +
            "from osm_road_segments rs, user_points up " +
            "where " +
            "drive_time is not null " +
            "and ST_DWithin(up.geom::geography, rs.seg_geom::geography, ${tolerance}) " +
            "and up.id = #{pointId}")
    void fillSpanningTreeCalculationQueue(@Param("pointId") UUID pointId, @Param("tolerance") Integer tolerance);

    @Select("select seg_id as segId, st_astext(seg_geom) as geometry, concat(st_x(seg_point), ' ', st_y(seg_point)) as pointCoordinates " +
            "from osm_road_segments_calculation_queue q " +
            "where  q.point_id = #{pointId} " +
            "limit 200")
    @MapKey("pointCoordinates")
    Map<String, CalculationQueueEntity> getPointsToCalculateFromQueue(@Param("pointId") UUID pointId);

    @Insert("<script>" +
            "insert into spanning_tree (point_id, geom) values " +
            "<foreach collection='treeEdges' item='edge' separator=',' > " +
            "  (#{edge.pointID}, spanning_tree_edge_geometry('SRID=4326;${edge.lineGeometry}'::geometry, ${edge.endDistance})) " +
            "</foreach>" +
            "</script>")
    void addSpanningTreeEdges(@Param("treeEdges") List<SpanningTreeEdge> treeEdges);

    @Delete("delete " +
            "from osm_road_segments_calculation_queue " +
            "where ST_DFullyWithin(ST_StartPoint(seg_geom), 'SRID=4326;${startPoint}'::geometry, 0.0001) " +
            "  and ST_DFullyWithin(ST_EndPoint(seg_geom), 'SRID=4326;${endPoint}'::geometry, 0.0001) " +
            "  and point_id = #{pointId}")
    int removeRoadSegmentGeometryFromQueue(@Param("startPoint") String startPoint,
                                    @Param("endPoint") String endPoint,
                                    @Param("pointId") UUID userPointId);

    @Delete("<script>" +
            "delete from osm_road_segments_calculation_queue " +
            "where " +
            "seg_id in " +
            "<foreach collection='segments' item='segment' separator=',' open='(' close=')'>" +
            "  #{segment.segId} " +
            "</foreach> " +
            "and point_id = #{pointId} " +
            "</script>")
    void removeRoadSegmentFromQueue(@Param("segments") Collection<CalculationQueueEntity> segments,
                                   @Param("pointId") UUID userPointId);
}