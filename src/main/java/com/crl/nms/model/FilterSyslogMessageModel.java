package com.crl.nms.model;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FilterSyslogMessageModel {

    private String facility;

    private String hostname;

    private String message;

    private String messageType;

    private String severity;

    private String timestamp;

    String limit;

    String offset;

}
