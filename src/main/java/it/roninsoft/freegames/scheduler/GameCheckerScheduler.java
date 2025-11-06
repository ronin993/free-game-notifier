package it.roninsoft.freegames.scheduler;

import it.roninsoft.freegames.model.GameOffer;
import it.roninsoft.freegames.service.EpicGamesService;
import it.roninsoft.freegames.service.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameCheckerScheduler {

    private final EpicGamesService epicGamesService;
    private final TelegramService telegramService;

    // simple in-memory store for already-sent titles
    private final Set<String> notifiedGames = new HashSet<>();

    @Scheduled(fixedRate = 1000 * 60 * 60 * 4) //every for hours
    public void checkNewGames() {
        log.info("Checking for new games...");
        List<GameOffer> offers = epicGamesService.getFreeGames();

        for (GameOffer offer : offers) {
            if (notifiedGames.add(offer.getTitle())) { // add returns false if already present
                String message = String.format(
                        """
                                \uD83C\uDFAE *New free game available!*
                                
                                Source: %s
                                Title: %s
                                Description: %s
                                \uD83D\uDD17 [Get it here](%s)""",
                        offer.getSource(),
                        offer.getTitle(),
                        offer.getDescription(),
                        offer.getUrl()
                );
                telegramService.sendMarkDownMessage(message);
            }
        }
        log.info("Check complete. {} offers found", offers.size());
    }
}
