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
public class TrapConfigurationPojo {

    String neKey;

    String trapOid;

    String neType;

    String trapType;

    String severity;

    String notify;

    String audio;

    String description;

    String logMsg;

    String alarmId;

    String nodeId;
}
