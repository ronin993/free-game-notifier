package it.roninsoft.freegames.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameOffer {

    private String title;
    private String source;
    private String description;
    private String url;
    private String imageUrl;
}
