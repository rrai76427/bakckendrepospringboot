package com.crl.nms.model;

import com.fasterxml.jackson.databind.JsonNode;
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
public class TemplateDataModel {

    String oid;

    String descr;

    String syntax;

    String interpretation;

    String unit;

    String dataType;

    JsonNode templateTableData;

}
