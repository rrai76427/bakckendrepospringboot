package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangePasswordModel {

    String userId;

    String oldPassword;

    String newPassword;

    String confirmPassword;
}
