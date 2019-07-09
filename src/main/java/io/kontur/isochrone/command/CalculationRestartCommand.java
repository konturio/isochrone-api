package io.kontur.isochrone.command;

import com.google.inject.Inject;
import com.google.inject.Provider;
import io.bootique.cli.Cli;
import io.bootique.command.CommandOutcome;
import io.bootique.command.CommandWithMetadata;
import io.bootique.meta.application.CommandMetadata;
import io.kontur.isochrone.dao.IsochroneDAO;
import io.kontur.isochrone.domain.Isochrone;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.function.Function;

/**
 * Command that searches for uncalculated isochrones and pushes it into calculation processor.
 */
public class CalculationRestartCommand extends CommandWithMetadata {

    private static final Logger LOG = LoggerFactory.getLogger(CalculationRestartCommand.class);
    private final Provider<FluxSink<Isochrone>> calculationProcessor;
    private final Provider<IsochroneDAO> isochroneDAO;

    @Inject
    public CalculationRestartCommand(Provider<FluxSink<Isochrone>> calculationProcessor,
                                     Provider<IsochroneDAO> isochroneDAO) {
        super(createMetadata());
        this.calculationProcessor = calculationProcessor;
        this.isochroneDAO = isochroneDAO;
    }

    private static CommandMetadata createMetadata() {
        return CommandMetadata.builder(CalculationRestartCommand.class).description("Restarts isochrone calculation.")
                .build();
    }

    @Override
    public CommandOutcome run(Cli cli) {
        try {
            Mono.fromCallable(() -> isochroneDAO.get().getNotCalculated())
                    .filter(CollectionUtils::isNotEmpty)
                    .doOnNext(isochrones -> LOG
                            .info("Restarting calculation process. The number of isochrones to calculate: {}",
                                    isochrones.size()))
                    .flatMapIterable(Function.identity())
                    .doOnNext(isochrone -> calculationProcessor.get().next(isochrone))
                    .doOnError(throwable -> LOG.error(throwable.getMessage(), throwable))
                    .subscribeOn(Schedulers.elastic())
                    .subscribe();
        } catch (Exception e) {
            return CommandOutcome.failed(1, e);
        }
        return CommandOutcome.succeeded();
    }

}
