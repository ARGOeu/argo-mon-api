package org.grnet.status.enums;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RecomputationDefinitionStatus {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    DONE("done");

    private final String value;

    RecomputationDefinitionStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static RecomputationDefinitionStatus fromValue(String value) {
        for (var status : values()) {
            if (status.value.equalsIgnoreCase(value)) return status;
        }
        throw new IllegalArgumentException("Invalid recomputation status: " + value);
    }
}
