package com.crl.nms.messages;

import lombok.*;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Setter
public class LineDetails {

    private String lineName;

    private String color;

    private String lineId;

    private List<Station> stationList;
}
