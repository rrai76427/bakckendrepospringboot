package com.crl.nms.model;

import lombok.*;
import java.util.Date;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThresholdConfigModel {

    private String neKey;

    private String deviceName;

    private int threshold;

    private int currentValue;

    private Date updateTime;
}
