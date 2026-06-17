package com.crl.nms.utility;

import lombok.Getter;
import java.util.HashMap;
import java.util.Map;

@Getter
public enum DeviceStatus {
    HEALTHY(1),
    PARTIAL_HEALTHY(2),
    DOWN(3);

    private final int value;

    private static final Map<Short, DeviceStatus> valueToEnumMap = new HashMap<>();

    static {
        for (DeviceStatus status : DeviceStatus.values()) {
            valueToEnumMap.put((short) status.value, status);
        }
    }

    DeviceStatus(int value) {
        this.value = value;
    }

    public static String getDeviceStatusByKey(short value) {
        DeviceStatus status = valueToEnumMap.get(value);
        return status != null ? status.name() : null;
    }
}
