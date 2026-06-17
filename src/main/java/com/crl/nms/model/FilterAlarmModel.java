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
public class FilterAlarmModel {

    String fromClearingDateTime;

    String toClearingDateTime;

    String fromReceivingDateTime;

    String toReceivingDateTime;

    String faultStatus;

    String severity;

    String deviceType;

    String alarmDescription;

    String deviceName;

    String deviceIp;

    String offset;

    String limit;

    String sortBy;

    String sortOrder;
}
