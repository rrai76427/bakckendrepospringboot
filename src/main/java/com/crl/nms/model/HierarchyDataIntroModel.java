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
public class HierarchyDataIntroModel {

    String hierarchyConfigType;

    HierarchyDataModel data;
}
