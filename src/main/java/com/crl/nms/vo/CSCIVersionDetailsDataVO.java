package com.crl.nms.vo;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CSCIVersionDetailsDataVO {

    private List<CSCIVersionVO> data;
}
