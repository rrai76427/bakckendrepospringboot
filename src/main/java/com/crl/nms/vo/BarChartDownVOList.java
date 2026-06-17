package com.crl.nms.vo;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BarChartDownVOList {

    List<String> dataX;

    List<BarChartDownVO> dataListY;
}
