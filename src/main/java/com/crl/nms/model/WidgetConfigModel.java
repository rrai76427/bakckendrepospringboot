package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WidgetConfigModel {

    String dashboardName;

    String dashboardId;

    String userName;

    String defaultFlag;

    String dashboardDescription;

    List<WidgetInfoModel> dashboardData;
}
