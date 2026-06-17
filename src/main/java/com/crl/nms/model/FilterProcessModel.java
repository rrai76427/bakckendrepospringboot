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
public class FilterProcessModel {

    String fromDatetime ;

    String toDatetime;

    String deviceType;

    String deviceName;

    String offset;

    String limit;

    String proState;

    String proName;

    String sortBy;

    String sortOrder;
}
