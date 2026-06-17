package com.crl.nms.vo;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NeProcessDetailsDataVO {

    private List<NeProcessDetailsVO> data;
}
