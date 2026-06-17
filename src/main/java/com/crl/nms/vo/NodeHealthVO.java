package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NodeHealthVO {

    private String dt_RowId;

    private String updatedDateTime;

    private String healthStr;

    private String nodeIdStr;

    private String healthColorStr;

    private String nodeId;
}
