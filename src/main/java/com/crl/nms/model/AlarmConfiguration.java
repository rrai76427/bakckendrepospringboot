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
public class AlarmConfiguration {

    private String alarmName;

    private String desc;

    private String notification;

    private String severity;

    private String userName;
}
