package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardVO {

    private short sNo;

    private String neName;

    private String neIP;

    private String alarmDesc;

    private String neType;

    private String neTypeStr;

    private String appName;

    private String severity;

    private String severityStr;

    private String severityClr;

    private String nekey;

    private String recvDateTime;

    private String cpuUsage;

    private String ramUsage;

    private String faultStatus;

    private String faultStatusStr;

    private String neStatus;

    private String neStatusStr;

    private String neStatusClr;

    private String neStatusIcon;

    private String criticalCnt;

    private String majorCnt;

    private String informativeCnt;

    private String downCnt;
}
