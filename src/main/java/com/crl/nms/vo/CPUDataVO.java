package com.crl.nms.vo;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CPUDataVO {

    private List<CPUInfoVO> data;
}
