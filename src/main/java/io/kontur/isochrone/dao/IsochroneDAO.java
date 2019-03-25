package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.Tile;
import io.kontur.isochrone.domain.mapper.IsochroneMapper;
import javax.inject.Inject;
import org.mybatis.guice.transactional.Transactional;

/**
 * Data access object for isochrone-related data.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
@Transactional
public class IsochroneDAO {
    
    private final IsochroneMapper mapper;

    @Inject
    public IsochroneDAO(IsochroneMapper mapper) {
        this.mapper = mapper;
    }
    
    /**
     * Fetches a tile in MVT format.
     *
     * @param id id of an isochrones set
     * @param zoom zoom factor
     * @param x index of the tile on the x axis
     * @param y index of the tile on the y axis
     * @return tile in MVT format
     */
    public Tile getTileById(String id, Integer zoom, Integer x, Integer y) {
        return mapper.getTileById(id, zoom, x, y);
    }
    
}
