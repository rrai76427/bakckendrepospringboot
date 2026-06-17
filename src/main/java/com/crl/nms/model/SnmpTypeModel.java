package com.crl.nms.model;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SnmpTypeModel {

    String ifType;

    List<SnmpStatus> ifTypeList;
}
