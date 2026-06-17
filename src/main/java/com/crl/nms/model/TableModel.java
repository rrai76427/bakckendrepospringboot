package com.crl.nms.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TableModel {

    String walkCommand;

    String oid;

    String paramName;
}
