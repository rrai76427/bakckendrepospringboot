package com.crl.nms.model;

import lombok.*;

import java.util.List;

/**
 *
 * @author satwikanmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HierarchyDataModel {

    Integer nodeId;

    String  nodeName;

    String  dbIp;

    String  lat;

    String  latDir;

    String  location;

    String  locationCode;

    String  longDir;

    String  longitude;

    String  nmsIp;

    Short   nodeLevel;

    Short   nodeStatus;

    Short   nodeState;

    List<HierarchyDataModel> children;
}
