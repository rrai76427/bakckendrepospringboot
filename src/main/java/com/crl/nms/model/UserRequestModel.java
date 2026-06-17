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
public class UserRequestModel {

    String limit;

    String offset;

    String firstName;

    String lastName;

    String userRole;

    String userContact;

    String userEmail;

    String userId;

    String sortBy;

    String sortOrder;

    String userStatus;

}
