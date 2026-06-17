package com.crl.nms.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PatchListModel {

    String status;

    String uploadStartDate;

    String uploadEndDate;

    String processName;

    String deviceName;

    String deviceIp;

    String deviceTypeStr;
}
