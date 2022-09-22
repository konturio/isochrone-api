package io.kontur.isochrone.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.kontur.isochrone.dto.PopulationApiInputDTO;
import io.kontur.isochrone.dto.PopulationApiOutputDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.ByteBufFlux;
import reactor.netty.http.client.HttpClient;

import java.util.List;

@Component
public class PopulationServiceImpl implements PopulationService {

    private static final Logger LOG = LoggerFactory.getLogger(PopulationServiceImpl.class);
    private static final Gson gson = new Gson();
    private final String populationApiLink;
    public PopulationServiceImpl(String populationApiLink) {
        this.populationApiLink = populationApiLink;
    }

    @Override
    public Flux<PopulationApiOutputDTO> getDtos(List<PopulationApiInputDTO> apiInput) {
        String json = gson.toJson(apiInput);
        LOG.info("PopulationAPI input json size: {}", json.length());
        return HttpClient.create()
            .wiretap()
            .headers(entries -> entries.add("Content-Type", "application/json")
                .add("User-Agent", "IsochroneAPI")) //todo test
            .post()
            .uri(populationApiLink + "/population/several")
            .send(ByteBufFlux.fromString(Flux.just(json)))
            .responseSingle((resp, cont) ->
            {
                if (resp.status().code() == 200) {
                    return cont.asString();
                } else {
                    String message = resp.status().reasonPhrase();
                    int code = resp.status().code();
                    LOG.error(String.format("The request finished with error: %d %s. URI: %s", code,
                        message,
                        resp.uri()));
                    return Mono.empty();
                }
            })
            .flatMapIterable(s -> gson.fromJson(s, new TypeToken<List<PopulationApiOutputDTO>>() {}.getType()))
            .cast(PopulationApiOutputDTO.class);
    }
}
