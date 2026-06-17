package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Satwik Anmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeverityByDeviceTypeModel {

    private String                  deviceType;

    private List<AlarmSummaryModel> severityData;

    private List<AlarmDataModel>    top10Data;
}
