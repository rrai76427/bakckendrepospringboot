package com.crl.nms.model;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NmsNeDetailModel {

    private String neKey;

    private String neStatus;

    private String neIp;

    private Short neType;

    private String neTypeStr;

    private String neDesc;

    //private Integer nodeKey;

    private int nodeId;

    private String neGroup;
}
