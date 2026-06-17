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
public class FilterAlarmClassificationModel {

    String severity;

    String audio;

    String description;

    String offset;

    String limit;

}
