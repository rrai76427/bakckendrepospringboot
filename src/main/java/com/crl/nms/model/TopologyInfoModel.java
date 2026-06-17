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
public class TopologyInfoModel {

    String id;

    String name;

    String x;

    String y;

    String width;

    String height;

    String fill;

    List<ElementListModel> elementList;

}
