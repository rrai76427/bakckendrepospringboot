package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CPUInfoVO {

    String sno;

    String datetime;

    String cpuPercent;

    String steal;

    String nice;

    String wait;

    String userSpace;

    String system;

    String idle;

    String hwInteruppt;

    String swInteruppt;
}
