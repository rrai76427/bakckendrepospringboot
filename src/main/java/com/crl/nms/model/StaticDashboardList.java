package com.crl.nms.model;

import com.crl.nms.databases.StaticDashboard;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaticDashboardList {

    List<StaticDashboard> staticDashboard;
}
