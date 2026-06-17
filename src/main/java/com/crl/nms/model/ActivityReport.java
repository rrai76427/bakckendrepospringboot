package com.crl.nms.model;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ActivityReport {

    String firstname;

    String lastname;

    String email;

    String activitydesc;

    String recvdate;
}
