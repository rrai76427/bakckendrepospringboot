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
public class TreeChildrenResponseModel {

    String key;

    String name;

    String value;

    String isChild;

    List<TreeChildInfoModel> children;
}
