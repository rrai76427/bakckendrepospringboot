package com.crl.nms.vo;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AlarmViewVO {

    private String dt_RowId;

    private String neStatus;

    private String neName;

    private String neIp;

    private String neType;

    private String neTypeStr;

    private String severity;

    private String severityStr;

    private String severityColor;

    private String alarmDesc;

    private String recvDateTime;

    private String clearingDateTime;

    private String faultStatus;

    private String faultStatusStr;

    private String tagNo;

    private String nekey;

    private String alarmId;

    private String ackFlag;

    private String notification;

    private String notificationStr;

    private String alarmCount;

    private String probableCause;

    private String risk;

    private String remedialAction;
}
