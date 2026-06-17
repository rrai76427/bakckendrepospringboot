package com.crl.nms.vo;

import lombok.*;

@Getter
@Setter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CSCIVersionVO {

    String csciModuleId;

    String csciName;

    String versionNo;

    String releaseDT;

    String buildDT;

    String checksum;

    String size;

    String remark;

    String nodeId;

    String nekey;

    String updatedOn;
}
