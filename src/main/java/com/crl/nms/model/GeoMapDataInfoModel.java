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
public class GeoMapDataInfoModel {

    String id;

    String nodeName;

    String latitude;

    String longitude;
}
