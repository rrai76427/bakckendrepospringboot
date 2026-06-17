package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDashboardModel {

    String deviceName;

    String deviceTypeStr;

    String deviceType;

    String deviceIp;

    String deviceStatus;

    String deviceStatusStr;

    String deviceStatusClr;

    String nekey;

    String nodeId;

    String nodeName;

    String downTime;

    String upTime;

    String url;
}
