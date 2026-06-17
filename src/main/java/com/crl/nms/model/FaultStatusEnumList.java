package com.crl.nms.model;

import com.crl.nms.databases.FaultStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FaultStatusEnumList {

    List<FaultStatusEnum> faultStatus;
}
