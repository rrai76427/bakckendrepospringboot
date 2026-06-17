package com.crl.nms.messages;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserInformation {

    public String firstName;

    public String lastName;

    public String userRole;

    public String userEmail;

    public String userContact;

    public String userId;

    public String userGender;

    public String lastLoginTimeStamp;

    public String lastLogoutTimeStamp;

    public JsonNode sysRoleData;

    public JsonNode systemAttached;

    public String userStatus;
}
