package com.crl.nms.model;

import lombok.*;

import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceSummaryCountResponse {

    String value;

    String name;

    List<DeviceInfoModel> statusData;
}
