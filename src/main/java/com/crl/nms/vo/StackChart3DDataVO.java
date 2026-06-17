package com.crl.nms.vo;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StackChart3DDataVO {

    List<String> dataX;

    List<Stack3DChartVO> dataListY;
}
