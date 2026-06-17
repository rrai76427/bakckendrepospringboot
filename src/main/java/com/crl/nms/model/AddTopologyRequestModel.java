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
public class AddTopologyRequestModel {

    String nodeId;

    String nodeName;

    String databaseIp;

    String latitude;

    String latitudeDirection;

    String locationCode;

    String locationUi;

    String location;

    String longitude;

    String longitudeDirection;

    String nmsIp;

    String nodeLevel;

    String geomapType;

    String criticalNode;

    String nodeState;

    String nodeStatus;

}
