package com.crl.nms.databases;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.Date;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "NMS_SNMP_ENTERPRISE_INFO")
@Entity
@Transactional
@Embeddable
public class SnmpEnterpriseInfo {

    @Id
    SnmpEnterpriseInfoPK snmpEnterpriseInfoPK;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ROW_VALUE")
    private JsonNode rowValue;

    @Column(name = "UPDATED_ON")
    private Date updatedOn;
}
