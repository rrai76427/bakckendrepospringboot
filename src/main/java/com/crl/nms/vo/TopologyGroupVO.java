package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TopologyGroupVO {

    String groupName;

    String xcoordinate;

    String ycoordinate;

    String height;

    String width;
}
