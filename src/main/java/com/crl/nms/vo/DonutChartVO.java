package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DonutChartVO {

    private String label;

    private long value;

    private String color;

    private int pos;
}
