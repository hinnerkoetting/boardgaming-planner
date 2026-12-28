package de.oetting.bgp.game.entity;

public enum VideoCategory {

    REVIEW("review"),
    SESSION("session"),
    INSTRUCTIONAL("instructional"),
    INTERVIEW("interview"),
    UNBOXING("unboxing"),
    HUMOR("humor"),
    OTHER("other");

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
