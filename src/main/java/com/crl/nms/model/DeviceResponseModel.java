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
public class DeviceResponseModel {

    List<DeviceDashboardModel> data;

    String total;

    String type;

    String remarks;
}
