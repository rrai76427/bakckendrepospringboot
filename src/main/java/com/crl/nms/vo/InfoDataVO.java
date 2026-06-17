package com.crl.nms.vo;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InfoDataVO {

    private List<InfoVO> data;
}
