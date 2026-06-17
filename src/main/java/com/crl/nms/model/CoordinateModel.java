package com.crl.nms.model;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CoordinateModel {

    String key;

    String xcoordinate;

    String ycoordinate;
}
