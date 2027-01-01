package de.oetting.bgp.game.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import de.oetting.bgp.game.entity.Game;
import de.oetting.bgp.game.entity.VideoCategory;

public class VideoModel {

    private int rank;

    private String title;
    private VideoCategory category;
    private String url;

    @JsonBackReference("game-video")
    private Game game;

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public VideoCategory getCategory() {
        return category;
    }

    public void setCategory(VideoCategory category) {
        this.category = category;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }
}
