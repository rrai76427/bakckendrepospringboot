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
public class WidgetInfoModel {

    String widgetConfigId;

    String widgetId;

    String widgetTitle;

    String parameterId;

    List<String> neType;

    String computationalSubjectId;

    List<String> neKey;

    String x;

    String y;

    String h;

    String w;

    String refreshRate;

    String durationId;

    String fromDate;

    String toDate;

    String limit;

    String offset;

    String ifIndex;

}
