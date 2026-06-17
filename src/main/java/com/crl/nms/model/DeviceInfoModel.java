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
public class DeviceInfoModel {

    String id;

    String neName;

    String neIp;

    String neType;

    String neTypeStr;

    String neStatus;

    String neStatusStr;

}
