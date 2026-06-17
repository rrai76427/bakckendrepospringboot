package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LinkDataGoJsVo{

    private String fromKey;

    private String toKey;

    private String status;

    private String statusStr;

    private String fromPort;

    private String toPort;

    private String fromIp;

    private String toIp;

    private String fromName;

    private String toName;
}
