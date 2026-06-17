package com.crl.nms.model;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SyslogTimelineInfoModel {

    String facility;

    String hostname;

    String message;

    String messageType;

    String sevirity;

    String receivingDateTime;
}
