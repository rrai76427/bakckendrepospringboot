package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashToolTipVO {

    String neName;

    String neIp;

    String neTypeStr;

    String criticalCnt;

    String nonCriticalCnt;

    String informCnt;
}
