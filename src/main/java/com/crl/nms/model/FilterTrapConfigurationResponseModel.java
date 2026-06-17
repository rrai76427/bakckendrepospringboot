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
public class FilterTrapConfigurationResponseModel {

    String neKey;

    String neName;

    String neIp;

    String trapOid;

    String neType;

    String neTypeStr;

    String trapType;

    String notification;

    String notificationStr;

    String audio;

    String audioStr;

    String description;

    String logMessage;

    String alarmId;

    String nodeId;

    String severity;

    String severityStr;
}
