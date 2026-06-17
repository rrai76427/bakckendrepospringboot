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
public class FilterSnmpModel {

    String profileName;

    String community;

    String version;

    String port;

    String offset;

    String limit;

    String sortBy;

    String sortOrder;
}
