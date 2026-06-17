package com.crl.nms.vo;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StackChartDataVO {

    List<String> dataX;

    List<StackChartVO> dataListY;

    long count;
}
