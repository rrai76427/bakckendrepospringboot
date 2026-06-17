package com.crl.nms.vo;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Stack3DChartVO {

    String label;

    String backgroundColor;

    List<Float> data;
}
