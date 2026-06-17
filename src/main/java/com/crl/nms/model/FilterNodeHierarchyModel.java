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
public class FilterNodeHierarchyModel {

    String nodeId;

    String nodeName;

    String location;

    String parentNodeId;

    String nmsIp;

    String nodeStatus;

    String criticalNode;

    String geomapType;

    String sortBy;

    String sortOrder;

    String limit;

    String offset;
}
