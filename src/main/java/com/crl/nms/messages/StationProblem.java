package com.crl.nms.messages;

import lombok.*;

import java.math.BigInteger;

/**
 *
 * @author satwikanmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StationProblem {

    BigInteger alarmId;

    String receivingDateTime;

    Short severity;

    String severityStr;

    String alarmDescription;

    String deviceType;

    String deviceTypeStr;

    String deviceName;

    String deviceIp;

    String deviceStatus;

    String deviceStatusStr;
}
