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
public class DefaultModel {

    Object default_id;

    String deviceType;

    String deviceTypeStr;
}
