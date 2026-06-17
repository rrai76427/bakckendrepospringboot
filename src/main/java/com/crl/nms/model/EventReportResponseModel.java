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
@AllArgsConstructor
@NoArgsConstructor
public class EventReportResponseModel {

    List<ActivityReport> data;

    String totalCount;
}
