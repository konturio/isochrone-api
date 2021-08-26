package io.kontur.isochrone.service;

import io.kontur.isochrone.dto.PopulationApiInputDTO;
import io.kontur.isochrone.dto.PopulationApiOutputDTO;
import reactor.core.publisher.Flux;

import java.util.List;

public interface PopulationService {
    Flux<PopulationApiOutputDTO> getDtos(List<PopulationApiInputDTO> apiInput);
}
