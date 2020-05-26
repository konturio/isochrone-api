package io.kontur.isochrone.test.spy;

import io.kontur.isochrone.domain.Isochrone;
import io.kontur.isochrone.dto.IsochroneDTO;
import io.kontur.isochrone.service.IsochroneCalculationService;
import org.mockito.Mockito;

import javax.inject.Inject;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class SpyIsochroneCalculationServiceImpl implements IsochroneCalculationService {

    public final IsochroneCalculationService delegate;

    @Inject
    public SpyIsochroneCalculationServiceImpl(IsochroneCalculationService original) {
        this.delegate = Mockito.spy(original);
    }

    @Override
    public Isochrone obtainIsochrone(IsochroneDTO isochroneDTO) {
        return delegate.obtainIsochrone(isochroneDTO);
    }

    @Override
    public byte[] calculateWKB(IsochroneDTO isochroneDTO) {
        return delegate.calculateWKB(isochroneDTO);
    }

    @Override
    public CompletableFuture<Map<String, Map<String, Integer>>> calculatePopulation(String id) {
        return delegate.calculatePopulation(id);
    }
}
