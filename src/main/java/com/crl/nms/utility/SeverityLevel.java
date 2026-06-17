package com.crl.nms.utility;

import lombok.Getter;
import java.util.HashMap;
import java.util.Map;

@Getter
public enum SeverityLevel {
    CRITICAL(1),
    MAJOR(2),
    MINOR(3),
    WARNING(4);

    private final int value;
    private static final Map<Short, SeverityLevel> valueToEnumMap = new HashMap<>();

    static {
        for (SeverityLevel level : SeverityLevel.values()) {
            valueToEnumMap.put((short) level.value, level);
        }
    }

    SeverityLevel(int value) {
        this.value = value;
    }

    public static String getSeverityTitleByKey(short value) {
        SeverityLevel level = valueToEnumMap.get(value);
        return level != null ? level.name() : null;
    }
}
