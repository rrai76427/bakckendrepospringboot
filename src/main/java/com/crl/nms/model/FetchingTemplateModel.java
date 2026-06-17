package com.crl.nms.model;

import lombok.*;
import java.util.List;


/**
 *
 * @author Satwik Anmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FetchingTemplateModel<T> {

    List<T> data;

    String total;

    String type;

    String remarks;
}
