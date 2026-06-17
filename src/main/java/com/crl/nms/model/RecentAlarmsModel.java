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
public class RecentAlarmsModel {

    private List<SeverityByDeviceTypeModel> data;

    private String type;

    private String remarks;
}
