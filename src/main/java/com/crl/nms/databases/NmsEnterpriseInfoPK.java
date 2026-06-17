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
public class NmsEnterpriseInfoPK {


    @Column(name = "ENTERPRISE_ID")
    private String enterpriseId;

    @Column(name = "SYSTEM_ID")
    private String systemId;
}
