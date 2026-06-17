package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SnmpInfo {

    String neKey;

    String ipAddress;

    List<LeafModel> leafObjectList;

    List<TableModel> tableObjectList;

    String walkCommand;
}
