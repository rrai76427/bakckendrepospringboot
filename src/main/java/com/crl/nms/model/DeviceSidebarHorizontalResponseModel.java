package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceSidebarHorizontalResponseModel {

    String deviceTypeStr;

    String deviceType;

    Object data;
}
