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
public class TemplateModel {

    String deviceType;

    String templateName;

    List<TemplateDataModel> templateData;
}
