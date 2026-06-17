package com.crl.nms.messages;

import lombok.*;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserInformationResponse {

    public List<UserInformation> data=new ArrayList<>();
}
