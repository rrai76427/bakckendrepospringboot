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
public class TopologyConfigModel {

    String topologyName;

    String topologyId;

    String userName;

    String defaultFlag;

    String topologyDescription;

    List<TopologyInfoModel> topologyData;
}
