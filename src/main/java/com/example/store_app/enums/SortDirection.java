package com.example.store_app.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Direction for sorting products")
public enum SortDirection {
    @Schema(description = "Ascending order (for prices: lowest first, for categories: A-Z)")
    LOWEST("lowest", "from lowest to highest price"),

    @Schema(description = "Descending order (for prices: highest first, for categories: Z-A)")
    HIGHEST("highest", "from highest to lowest price"),

    @Schema(description = "Alphabetical order (A-Z)")
    A_Z("a-z", "alphabetical order A-Z"),

    @Schema(description = "Reverse alphabetical order (Z-A)")
    Z_A("z-a", "reverse alphabetical order Z-A");

    private final String value;
    private final String description;

    SortDirection(String value, String description) {
        this.value = value;
        this.description = description;
    }

    public String getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static SortDirection fromValue(String value) {
        for (SortDirection direction : values()) {
            if (direction.value.equalsIgnoreCase(value)) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Unknown sort direction: " + value +
                ". Available values: 'lowest', 'highest', 'a-z', 'z-a'");
    }

    public boolean isAscending() {
        return this == LOWEST || this == A_Z;
    }

    public boolean isForPrice() {
        return this == LOWEST || this == HIGHEST;
    }

    public boolean isForCategory() {
        return this == A_Z || this == Z_A;
    }
}