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

    public static VideoCategory fromImportCode(String importCode) {
        for (VideoCategory category : VideoCategory.values()) {
            if (category.getImportCode().equals(importCode)) {
                return category;
            }
        }
        return OTHER;
    }
}
