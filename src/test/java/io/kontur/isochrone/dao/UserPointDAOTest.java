package io.kontur.isochrone.dao;

import io.kontur.isochrone.domain.UserPoint;
import io.kontur.isochrone.domain.mapper.UserPointMapper;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

public class UserPointDAOTest {

    @Test
    public void createTest() {
        UserPointMapper mapper = mock(UserPointMapper.class);
        UserPointDAO dao = new UserPointDAO(mapper);
        UserPoint userPoint = dao.create("POINT(0 1)");
        assertNotNull(userPoint);
        assertEquals("POINT(0 1)", userPoint.getGeom());
        assertFalse(userPoint.isCalculated());
        Mockito.verify(mapper, times(1)).create(userPoint);
    }

    @Test
    public void existingPointTest() {
        UserPoint userPoint = new UserPoint();
        userPoint.setId(UUID.randomUUID());
        userPoint.setGeom("POINT(0 1)");

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByGeometry(userPoint.getGeom())).thenReturn(userPoint);

        UserPointDAO userPointDAO = new UserPointDAO(mapper);
        userPointDAO.generateSpanningTree(userPoint.getGeom());

        Mockito.verify(mapper, times(0)).create(any());
        Mockito.verify(mapper, times(0)).generateSpanningTree(userPoint.getId());
        Mockito.verify(mapper, times(0)).markPointCalculated(userPoint.getId());
    }

    @Test
    public void calculatePointTest() {
        String point = "POINT(0 1)";

        UserPointMapper mapper = mock(UserPointMapper.class);
        when(mapper.getByGeometry(point)).thenReturn(null);

        UserPointDAO userPointDAO = new UserPointDAO(mapper);
        userPointDAO.generateSpanningTree(point);

        Mockito.verify(mapper, times(1)).create(any());
        Mockito.verify(mapper, times(1)).generateSpanningTree(any());
        Mockito.verify(mapper, times(1)).markPointCalculated(any());
    }
}