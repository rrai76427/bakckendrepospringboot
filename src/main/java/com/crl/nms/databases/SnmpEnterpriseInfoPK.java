package com.crl.nms.databases;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@AllArgsConstructor
@Builder
@Setter
@Getter
@Embeddable
@NoArgsConstructor
public class SnmpEnterpriseInfoPK {

    @Column(name = "NEKEY")
    private String neKey;

    @Column(name = "TABLE_OID")
    private String tableOid;

    @Column(name = "ROW_ID")
    private String rowId;
}
