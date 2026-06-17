package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HierarchyConfigModel {

    String hierarchyName;

    String hierarchyId;

    String userName;

    String defaultFlag;

    String hierarchyDescription;

    List<HierarchyInfoModel> hierarchyData;
}
