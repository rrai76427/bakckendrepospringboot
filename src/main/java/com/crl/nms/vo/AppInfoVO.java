package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppInfoVO {

    String procName;

    String procStatusStr;

    String procStatusClr;

    String procPath;

    String procCksum;

    String procState;

    String ioread;

    String iowrite;

    String procSize;

    String runDuration;

    String cpuUtilPercent;

    String memUtilPercent;

    String proState;

    String neName;
}
