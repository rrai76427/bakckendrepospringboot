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
public class TemplateTableDataModel {

    String parameterName;

    String parameterType;

    String parameterId;

    String parameterInterpretation;
}

