package de.oetting.bgp.game.entity;

public enum VideoCategory {
    
    REVIEW("Review"),
    SESSION("Session"),
    INSTRUCTIONAL("Instructional"),
    INTERVIEW("Interview"),
    UNBOXING("Unboxing"),
    HUMOR("Humor"),
    OTHER("Other");

    private final String importCode;

    VideoCategory(String importCode) {
        this.importCode = importCode;
    }

    public String getImportCode() {
        return importCode;
    }
}
