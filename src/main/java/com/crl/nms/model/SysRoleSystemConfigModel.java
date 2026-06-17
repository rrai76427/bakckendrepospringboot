package com.crl.nms.model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.*;

/**
 *
 * @author Satwik Anmol
 */

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SysRoleSystemConfigModel {

    Integer userId;

    JsonNode details;
}
