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
public class UserActivityReportRequestModel {

    String limit;

    String offset;

    String fromDate;

    String toDate;

    String firstName;

    String lastName;

    String email;

    String sortBy;

    String sortOrder;
}
