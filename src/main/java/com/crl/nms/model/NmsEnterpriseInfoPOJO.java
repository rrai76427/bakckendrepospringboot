package com.crl.nms.model;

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
@NoArgsConstructor
public class NmsEnterpriseInfoPOJO {

    private String enterpriseId;

    private String systemId;

    private String companyName;

    private String vendorName;
}
