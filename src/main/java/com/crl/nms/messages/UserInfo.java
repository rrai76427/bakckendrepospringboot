package com.crl.nms.messages;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserInfo {

    String password;

    String userContact;

    String userEmail;

    String userRole;

    String firstName;

    String lastName;

    String gender;

    Short userStatus;
}
