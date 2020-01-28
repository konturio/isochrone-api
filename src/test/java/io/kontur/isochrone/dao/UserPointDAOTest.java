package io.kontur.isochrone.dao;

import io.kontur.isochrone.config.IsochroneApiSettingsFactory;
import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import io.kontur.isochrone.utils.Encoding;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class UserPointDAOTest {

    @Test
    public void existingPointCalculatedTest() {
        UserPoint userPoint = new UserPoint();
        userPoint.setId(UUID.randomUUID());
        userPoint.setGeom("POINT(0 1)");
        userPoint.setCalculated(true);

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByGeometry(userPoint.getGeom())).thenReturn(userPoint);
        when(mapper.getForUpdate(any())).thenReturn(userPoint);

        UserPointDAO userPointDAO = new UserPointDAO(mapper, new IsochroneApiSettingsFactory());
        userPointDAO.generateSpanningTree(userPoint.getGeom());

        Mockito.verify(mapper, times(0)).create(any());
        Mockito.verify(mapper, times(0)).generateSpanningTree(eq(userPoint.getId()), anyInt());
        Mockito.verify(mapper, times(0)).markPointCalculated(userPoint.getId());
        Mockito.verify(mapper, times(1)).getForUpdate(any());
    }

    @Test
    public void existingPointNotCalculatedTest() {
        UserPoint userPoint = new UserPoint();
        userPoint.setId(UUID.randomUUID());
        userPoint.setGeom("POINT(0 1)");
        userPoint.setCalculated(false);

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByGeometry(userPoint.getGeom())).thenReturn(userPoint);
        when(mapper.getForUpdate(any())).thenReturn(userPoint);

        UserPointDAO userPointDAO = new UserPointDAO(mapper, new IsochroneApiSettingsFactory());
        userPointDAO.generateSpanningTree(userPoint.getGeom());

        Mockito.verify(mapper, times(0)).create(any());
        Mockito.verify(mapper, times(1)).generateSpanningTree(eq(userPoint.getId()), anyInt());
        Mockito.verify(mapper, times(1)).markPointCalculated(userPoint.getId());
        Mockito.verify(mapper, times(1)).getForUpdate(any());
    }

    @Test
    public void calculatePointTest() {
        String point = "POINT(0 1)";
        UserPoint userPoint = new UserPoint();
        userPoint.setGeom(Encoding.encodeSql(point));
        userPoint.setId(UUID.randomUUID());

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByGeometry(point)).thenReturn(null);
        when(mapper.getForUpdate(any())).thenReturn(userPoint);

        UserPointDAO userPointDAO = new UserPointDAO(mapper, new IsochroneApiSettingsFactory());
        userPointDAO.generateSpanningTree(point);

        Mockito.verify(mapper, times(1)).create(any());
        Mockito.verify(mapper, times(1)).generateSpanningTree(any(), anyInt());
        Mockito.verify(mapper, times(1)).markPointCalculated(any());
        Mockito.verify(mapper, times(1)).getForUpdate(any());
    }
}