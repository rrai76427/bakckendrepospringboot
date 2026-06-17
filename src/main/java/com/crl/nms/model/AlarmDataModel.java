package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Satwik Anmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlarmDataModel {

    private short   neStatus;

    private String  neName;

    private String  neIp;

    private String  neType;

    private String  neTypeStr;

    private short   severity;

    private String  severityStr;

    private String  alarmDesc;

    private String  recvDateTime;

    private String  clearingDateTime;

    private String  neKey;

    private String  alarmId;

    private String  ackFlag;

    private String  probableCause;

    private String  risk;

    private String  remedialAction;
}
