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
public class ThresholdDevice {

    public  String neKey;

    public String thresholdFor;

    public String thresholdValue;

    public String mountOn;

}
