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
public class NodeDataInfo {

    String neKey;

    String neIp;

    String neDesc;

    String neStatus;

    String neStatusStr;

    String deviceType;

    String deviceTypeStr;

    String nodeId;
}
