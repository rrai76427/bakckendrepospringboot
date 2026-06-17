package com.crl.nms.model;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseTopologyTreeNodeDTO {

    private Integer nodeId;

    private String nodeName;

    private Short noOfChildren=0;

    private List<ResponseTopologyTreeNodeDTO> children;
}
