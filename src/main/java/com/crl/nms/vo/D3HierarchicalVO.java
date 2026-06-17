package com.crl.nms.vo;

import lombok.*;
import java.util.List;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class D3HierarchicalVO {

    private String name;

    private String icon;

    private String nodeStatus;

    private String linkStatus;

    private String className;

    private List<D3HierarchicalVO> children;

    private String nodeId;

    private String tooltipStr;

    private String takenOver;

    private int level;

    private int count;

    private int no;

    private boolean child = false;
}
