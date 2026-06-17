package com.crl.nms.model;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSeverityRequestPojo {

    private Short alarmId;

    private Short newSeverity;
}
