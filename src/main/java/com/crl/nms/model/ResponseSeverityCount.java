package com.crl.nms.model;

import lombok.*;
import java.util.Map;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseSeverityCount {
   String remarks;
   String type;
   private Integer nodeCount;
   private Map<String, Integer> severityCounts;
}
