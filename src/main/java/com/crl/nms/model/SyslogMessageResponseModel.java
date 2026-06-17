package com.crl.nms.model;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SyslogMessageResponseModel {

    List<FilterSyslogMessageModel> data;

    String total;

    String type;

    String remarks;
}
