package com.crl.nms.vo;

import lombok.*;
import java.math.BigDecimal;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StackHighChart {

    private BigDecimal y;

    private String color;

    private String time;

    private String ip;

    private String desc;
}
