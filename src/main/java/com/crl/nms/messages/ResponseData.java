package com.crl.nms.messages;

import lombok.*;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ResponseData {

    private List<LineDetails> lineDetailsList;
}
