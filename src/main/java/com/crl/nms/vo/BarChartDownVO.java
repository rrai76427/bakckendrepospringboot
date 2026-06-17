package com.crl.nms.vo;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BarChartDownVO {

    public String name;

    public String color;

    public List<Long> data;
}
