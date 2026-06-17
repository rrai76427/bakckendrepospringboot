package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TemplatedLinkedTable {

    String templateName;

    String neType;

    String neTypeStr;

    List<LinkedToModel> linkedTo;

    String link;

    List<TemplateDataModel> templateData;
}
