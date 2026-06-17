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
public class GeoMapConfigModel {

    String geoMapName;

    String geoMapId;

    String userName;

    String defaultFlag;

    String GeoMapDescription;

    List<Object> geoMapData;
}
