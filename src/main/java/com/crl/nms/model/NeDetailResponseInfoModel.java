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
public class NeDetailResponseInfoModel {

    String neKey;

    String neIp;

    String neDescr;

    String neType;

    String neTypeName;
}
