package com.crl.nms.vo;

import lombok.*;

import java.util.List;

@Data
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class StackChartVO {

    public int index;

    public String name;

    public List<StackHighChart> data;
}
