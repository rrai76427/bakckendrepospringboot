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
public class EventReportModel {

    String fromDate;

    String toDate;

    String userName;

    String offset;

    String limit;
}
