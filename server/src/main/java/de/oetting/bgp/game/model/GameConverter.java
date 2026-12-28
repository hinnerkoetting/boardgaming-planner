package de.oetting.bgp.game.model;

import de.oetting.bgp.game.entity.Game;

public class GameConverter {

    public static GameModel convert(Game game) {
        var model = new GameModel();
        model.setThumbnailUrl(game.getThumbnailUrl());
        model.setDescription(game.getDescription());
        model.setId(game.getId());
        model.setImageUrl(game.getImageUrl());
        model.setName(game.getName());
        model.setMinPlayers(game.getMinPlayers());
        model.setMaxPlayers(game.getMaxPlayers());
        model.setPlayingTimeMinutes(game.getPlayingTimeMinutes());
        model.setUrl(game.getUrl());
        model.setBestNumberOfPlayers(game.getBestNumberOfPlayers().stream().toList());
        model.setRecommendedNumberOfPlayers(game.getRecommendedNumberOfPlayers().stream().toList());
        model.setVideos(game.getVideos().stream().map(VideoConverter::convert).toList());
        return model;
    }
}
