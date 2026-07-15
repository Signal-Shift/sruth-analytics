package ie.sruth.analytics.ingest.infrastructure.scheduler;

import ie.sruth.analytics.ingest.application.PollEnergyDataUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public final class EnergyPollScheduler {

    private static final Logger log = LoggerFactory.getLogger(EnergyPollScheduler.class);

    private final PollEnergyDataUseCase pollEnergyDataUseCase;

    public EnergyPollScheduler(final PollEnergyDataUseCase pollEnergyDataUseCase) {
        this.pollEnergyDataUseCase = pollEnergyDataUseCase;
    }

    @Scheduled(fixedDelayString = "${ingest.poll-interval-ms:300000}", initialDelay = 10000)
    public void pollEnergyData() {
        try {
            pollEnergyDataUseCase.execute();
        } catch (Exception e) {
            log.error("Scheduled energy poll failed", e);
        }
    }
}
