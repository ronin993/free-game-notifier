package it.roninsoft.freegames.service;

import com.fasterxml.jackson.databind.JsonNode;
import it.roninsoft.freegames.model.GameOffer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class EpicGamesService {

    private final WebClient webClient = WebClient.create("https://store-site-backend-static.ak.epicgames.com");

    public List<GameOffer> getFreeGames() {
        JsonNode root = webClient.get()
                .uri("/freeGamesPromotions?locale=en-US")
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        List<GameOffer> offers = new ArrayList<>();
        if (root == null) {
            log.warn("Epic Games API returned null");
            return offers;
        }
        JsonNode elements = root.path("data").path("Catalog").path("searchStore").path("elements");
        if (!elements.isArray()) {
            log.warn("Epic Games API returned no games");
            return offers;
        }

        for (JsonNode game : elements) {
            try {
                // Price check: free if discountPrice == 0
                JsonNode totalPrice = game.path("price").path("totalPrice");
                int discountPrice = totalPrice.path("discountPrice").asInt(-1);

                if (discountPrice != 0) {
                    continue;
                }

                String title = game.path("title").asText();
                String description = game.path("description").asText("");

                // Image (fallback to first key image)
                String imageUrl = "";
                JsonNode keyImages = game.path("keyImages");
                if (keyImages.isArray() && !keyImages.isEmpty()) {
                    imageUrl = keyImages.get(0).path("url").asText("");
                }

                // Get slug from catalogNs or offerMappings
                String pageSlug = game.path("catalogNs").path("mappings").isArray()
                        && !game.path("catalogNs").path("mappings").isEmpty()
                        ? game.path("catalogNs").path("mappings").get(0).path("pageSlug").asText("")
                        : game.path("productSlug").asText("");

                String url = pageSlug.isEmpty()
                        ? "https://store.epicgames.com/en-US/free-games"
                        : "https://store.epicgames.com/en-US/p/" + pageSlug;

                offers.add(new GameOffer(title, "Epic Games Store", description, url, imageUrl));
            } catch (Exception e) {
                log.error("Error processing game offer from Epic Games", e);
            }
        }

        log.info("Fetched {} free games from Epic Games Store", offers.size());
        return offers;
    }
}
