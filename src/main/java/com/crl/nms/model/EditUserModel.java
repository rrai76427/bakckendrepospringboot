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
public class EditUserModel {

    String userContact;

    String userEmail;

    String userRole;

    String userId;

    String firstName;

    String lastName;

    String gender;

}
