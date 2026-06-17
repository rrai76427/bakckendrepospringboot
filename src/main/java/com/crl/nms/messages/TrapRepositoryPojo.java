package com.crl.nms.messages;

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
public class TrapRepositoryPojo {

    String oid;

    String genericValue;

    String specificValue;

    String type;

    String name;

    String severity;

    String severityStr;

    String notification;

    String notificationStr;

    String description;

    String logMsg;

    String fwdValue;

    String alarmId;

    String neType;

    String neTypeStr;

    String audio;
}
