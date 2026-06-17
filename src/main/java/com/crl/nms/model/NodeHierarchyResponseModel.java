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
public class NodeHierarchyResponseModel {

    private String nodeId;

    private String nodeLevel;

    private String nodeName;

    private String location;

    private String locCode;

    private String reserve1;

    private String lat;

    private String latDir;

    private String longitude;

    private String longDir;

    private String parentNodeId;

    private String reserve2;

    private String noOfChild;

    private String locUi;

    private String nmsIp;

    private String nodeStatus;

    private String linkStatus;

    private String pollInterval;

    private String updatedBy;

    private String updatedOn;

    private String dbIp;

    private String xPos;

    private String yPos;

    private String criticalNode;

    private String geomapType;

    private String nodeState;

    //private String nodeKey;
}
