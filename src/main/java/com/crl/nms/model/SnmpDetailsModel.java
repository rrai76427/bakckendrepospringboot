package com.crl.nms.model;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SnmpDetailsModel {

    private String neKey;

    private String trapOid;

    private String updatedOn;

    private String paramName;

    private String paramValue;
}
