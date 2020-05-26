package io.kontur.isochrone.test;

import io.bootique.BaseModule;
import io.bootique.di.Binder;
import io.bootique.jersey.JerseyModule;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.dao.UserPointDAO;
import io.kontur.isochrone.service.IsochroneCalculationService;
import io.kontur.isochrone.test.spy.SpyIsochroneCalculationServiceImpl;

import static org.mockito.Mockito.mock;

public class TestModule extends BaseModule {

    @Override
    public void configure(Binder binder) {
        JerseyModule.extend(binder)
                .addResource(PopulationApiTestResource.class);

        binder.decorate(IsochroneCalculationService.class).before(SpyIsochroneCalculationServiceImpl.class);

        binder.override(IsochroneDAO.class).toInstance(mock(IsochroneDAO.class));
        binder.override(UserPointDAO.class).toInstance(mock(UserPointDAO.class));
    }
}
