package io.kontur.isochrone.domain;

/**
 * An envelope for tile's binary data.
 *
 * @author Oleg Kurbatov &lt;okurbatov@objectstyle.com&gt;
 */
public class Tile {
    
    private byte[] data;

    public byte[] getData() {
        return data;
    }
    
}
