package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Satwik Anmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceStatusByDeviceTypeModal {

    String deviceType;

    String deviceTypeDesc;

    List<DeviceStatusModal> deviceData;
}
