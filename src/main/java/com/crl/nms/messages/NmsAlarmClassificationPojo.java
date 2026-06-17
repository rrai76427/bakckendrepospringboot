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
public class NmsAlarmClassificationPojo {

    private Short alarmId;

    private String severity;

    private String severityStr;

    private String description;

    private Short infoEventFlg;

    private Short notification;

    private String correctiveAction;

    private String audio;

}
