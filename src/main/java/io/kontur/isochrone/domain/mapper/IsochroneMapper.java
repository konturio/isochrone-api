package io.kontur.isochrone.domain.mapper;

import io.kontur.isochrone.domain.Tile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * Provides methods for interaction with isochrone-related data.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Mapper
public interface IsochroneMapper {

    /**
     * Fetches a tile in MVT format.
     *
     * @param id id of an isochrones set
     * @param zoom zoom factor
     * @param x index of the tile on the x axis
     * @param y index of the tile on the y axis
     * @return tile in MVT format
     */
    @Select("SELECT ST_AsMVT(q, 'isochrone') as data from (SELECT ST_AsMVTGeom(geom, TileBBox(#{zoom}, #{x} ,#{y})) as g, minute FROM pgrouting_isochrones) as q")
    Tile getTileById(
            @Param("id") String id,
            @Param("zoom") Integer zoom,
            @Param("x") Integer x,
            @Param("y") Integer y
    );
    
}
