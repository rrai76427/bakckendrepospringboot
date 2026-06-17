package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Satwik Anmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlarmSummaryModel {

    private String severity;

    private long count;
}
