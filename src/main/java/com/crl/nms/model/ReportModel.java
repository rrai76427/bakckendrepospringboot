package com.crl.nms.model;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReportModel {

    String nename;

    String fromdatetime;

    String todatetime;

    String devicename;

    String devicetype;

    String username;

    String servType;

    String userRole;
}
