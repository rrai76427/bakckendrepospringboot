package com.crl.nms.model;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomDashboardTableModel {

    List<TableColumnModel> column;

    List<Map<String, Object>> row;
}
