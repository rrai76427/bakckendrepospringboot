package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InformativeViewVO {

    private String agencyDesc;

    private String neName;

    private String user;

    private String alarmDesc;

    private String recvDateTime;

    private String neKey;
}
