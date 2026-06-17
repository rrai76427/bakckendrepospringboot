package com.crl.nms.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LeafModel {

    String getCommand;

    String oid;

    String paramName;
}
