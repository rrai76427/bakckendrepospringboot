package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class InterfaceChart {

    private String nekey;

    private String ifTableType;

    private String fromDate;

    private String toDate;

    private String ifIndex;
}
