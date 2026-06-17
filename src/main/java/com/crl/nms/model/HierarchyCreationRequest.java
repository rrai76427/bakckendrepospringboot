package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author satwikanmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HierarchyCreationRequest {

    Integer                  hierarchyId;

    String                   hierarchyName;

    Integer                  defaultFlag;

    String                   description;

    HierarchyDataIntroModel  hierarchyData;
}
