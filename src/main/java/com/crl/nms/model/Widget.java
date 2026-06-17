package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Widget {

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

    WidgetReturnResultModel widgetData;
}
