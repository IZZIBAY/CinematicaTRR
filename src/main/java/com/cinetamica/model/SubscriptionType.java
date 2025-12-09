package com.cinetamica.model;

public enum SubscriptionType {
    GUEST("Гость", "guest"),
    STANDARD("Стандартный", "standard"),
    PREMIUM("Premium", "premium");
    
    private final String displayName;
    private final String cssClass;
    
    SubscriptionType(String displayName, String cssClass) {
        this.displayName = displayName;
        this.cssClass = cssClass;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getCssClass() {
        return cssClass;
    }
    
    public String getBadgeIcon() {
        switch (this) {
            case PREMIUM:
                return "fa-crown";
            case STANDARD:
                return "fa-user";
            case GUEST:
            default:
                return "fa-user-slash";
        }
    }
    
    public String getBadgeColor() {
        switch (this) {
            case PREMIUM:
                return "#FFD700"; // Золотой
            case STANDARD:
                return "#667eea"; // Фиолетовый
            case GUEST:
            default:
                return "#6c757d"; // Серый
        }
    }
}















