package com.crl.nms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DefaultEnterpriseConfigModel {

    private String templateName;

    private String trapOid;

    private String mibDataType;

    private String parameterName;

    private String interpretation;

    private String syntax;

    private short displayFlag;

    private short deviceType;
}
