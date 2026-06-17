package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NeTypeStatusCountVO {

    private Short neType;

    private String neTypeDesc;

    private long neTypeTotalCount;

    private long neStatusUpCount;

    private long neStatusPartialCount;

    private long neStatusDownCount;
}


