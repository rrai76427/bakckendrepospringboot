package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Entity
@Table(name = "NMS_ENTERPRISE_INFO")
@Data
@AllArgsConstructor
@Builder
@Setter
@Getter
@Embeddable
@NoArgsConstructor
public class NmsEnterpriseInfo {

    @Id
    public NmsEnterpriseInfoPK nmsEnterpriseInfoPK;

    @Column(name = "COMPANY_NAME")
    private String companyName;

    @Column(name = "VENDOR_NAME")
    private String vendorName;

    @Column(name = "RESERVE_1")
    private String reserve1;

    @Column(name = "RESERVE_2")
    private String reserve2;
}
