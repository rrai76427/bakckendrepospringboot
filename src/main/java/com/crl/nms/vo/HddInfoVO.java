package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HddInfoVO {

    private String hddNo;

    private String fileSys;

    private String size;

    private String usage;

    private String hddUtil;

    private String mountPath;

    private String update_time;
}
