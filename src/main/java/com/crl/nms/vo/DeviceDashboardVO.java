package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDashboardVO {

    String deviceName;

    String deviceTypeStr;

    String deviceType;

    String deviceIp;

    String deviceStatusStr;

    String deviceStatusClr;

    String nekey;

    String emsLink;

    String nodeId;

    String dt_RowId;

    String isCrtitcalFlag;

    String nodename;
}
