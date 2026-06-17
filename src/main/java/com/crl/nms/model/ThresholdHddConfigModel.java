package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThresholdHddConfigModel {

    private String neKey;

    private String deviceName;

    List<ThresholdHddConfigInfo> mountOnList;
}
