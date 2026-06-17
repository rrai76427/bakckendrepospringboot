package com.crl.nms.repository;

import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
public interface CustomDashboardQueryRepo {

    List<Object[]> findDynamicTable(String selectClause);
}
