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
public class ProcessTimelineInfoModel {

    String receivingDateTime;

    String severity;

    String description;

    String processName;

    String deviceType;

    String deviceName;

    String deviceStr;

    String processDesc;

}
