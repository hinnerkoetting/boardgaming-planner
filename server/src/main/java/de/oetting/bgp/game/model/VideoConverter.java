package de.oetting.bgp.game.model;

import de.oetting.bgp.game.entity.Video;

public class VideoConverter {

    public static VideoModel convert(Video video) {
        var model = new VideoModel();
        model.setRank(video.getRank());
        model.setTitle(video.getTitle());
        model.setCategory(video.getCategory());
        model.setUrl(video.getUrl());
        model.setGame(video.getGame());
        return model;
    }
}
