package com.crl.nms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.util.Map;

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
public class RoleConfiguration {

    private Map<String, RoleData> roles;
}
