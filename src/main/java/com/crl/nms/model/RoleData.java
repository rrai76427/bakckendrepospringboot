package com.crl.nms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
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
public class RoleData {

    private JsonNode configuration;

    private JsonNode help;

    private JsonNode main;

    private JsonNode report;

    private JsonNode user_management;

    private String first_name;

    private String last_name;

    private String email;

    private String password;

    private Short status;
}
