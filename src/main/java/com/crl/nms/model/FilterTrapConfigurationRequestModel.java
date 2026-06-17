package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FilterTrapConfigurationRequestModel {

    String deviceName;

    String trapOid;

    String alarmId;

    String description;

    String neType;

    String nodeId;

    String severity;

    String trapType;

    String sortBy;

    String orderBy;

    String offset;

    String limit;
}
