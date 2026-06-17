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
public class SysRoleMenuConfigModel {

    Integer     roleId;
    String      role;
    JsonNode    configuration;
    JsonNode    help;
    String      landingPage;
    JsonNode    main;
    JsonNode    report;
    JsonNode    userManagement;
}
