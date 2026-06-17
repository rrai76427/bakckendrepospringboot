package com.crl.nms.vo;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LineChartVO {

    List<String> dataListY = new ArrayList<>();

    List<String> timeListX = new ArrayList<>();
}
