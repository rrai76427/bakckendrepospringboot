package com.crl.nms.messages;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DeviceTypeDataPojo {

    String deviceType;

    Long healthy;

    Long partial_healthy;

    Long not_healthy;

    Long total_devices;

    Long total_alarms;
}
