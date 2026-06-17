package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NodeDataGoJsVo {

    private String key;

    private String nodePeerId;

    private String nodeIp;

    private String text;

    private String type;

    private String typeClick;

    private String nodeNameYO;

    private String status;

    private Boolean isGroup;

    private Boolean isCmmDevice = false;

    private String group;

    private String xCoordinate;

    private String yCoordinate;

    private String location;

    private String color = "white";

    private String dynamic = "0";

    private String data;
}
