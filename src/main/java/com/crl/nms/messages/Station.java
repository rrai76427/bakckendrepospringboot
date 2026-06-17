package com.crl.nms.messages;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Station {

    private String stationName;

    private String color;

    private String stationCode;

    private Integer problemCount;

    private List<StationProblem> problems;
}
