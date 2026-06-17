package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ConfigModel {

    private String neKey;

    private String neIp;

    private String thresholdParam;

    private String threshold;

    private String mountOn;

}
