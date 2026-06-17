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
public class AlarmNotificationModel {

    String neKey;

    String neIp;

    String neName;

    String alarmDescription;

    String receivingDateTime;

    String audio;
}
