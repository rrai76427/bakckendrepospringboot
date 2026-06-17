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
public class SystemConfigurationDetailModel {

    List<String> systemList;

    List<String> locationList;
}
