package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProcessViewVO {

    private String neName;

    private String name;

    private String status;

    private String procNo;

    private String statusStr;

    private String statusClr;

    private String procPath;

    private String procSize;

    private String procChksum;

    private String runDuration;

    private String cpuUtilPercent;

    private String memUtilPercent;

    private String ioreadBytes;

    private String iowriteBytes;

    private String proState;

    private String proStateClr;

    private String proStateStr;

    private String neKey;

    private String deviceType;

    private String deviceTypeStr;
}
