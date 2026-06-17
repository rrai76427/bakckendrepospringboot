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
public class GroupTopologyNeKeyResponseModel {

    String neKey;

    String x;

    String y;

    String neName;

    String neIp;

    String neStatus;

    String neStatusStr;

    String neType;

    String neTypeStr;
}
