package com.crl.nms.authModel;

import com.crl.nms.model.DefaultModel;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.*;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AuthenticationResponse {

  @JsonProperty("access_token")
  private String accessToken;

  @JsonProperty("refresh_token")
  private String refreshToken;

  @JsonProperty("user_id")
  private Integer userId;

  @JsonProperty("gender")
  private String gender;

  @JsonProperty("first_name")
  private String firstName;

  @JsonProperty("last_name")
  private String lastName;

  @JsonProperty("email")
  private String email;

  @JsonProperty("user_status")
  private Short userStatus;

  @JsonProperty("role")
  private String role;

  @JsonProperty("default_dashboard_id")
  private Integer defaultDashboardId;

  @JsonProperty("default_topology_id")
  private Integer defaultTopologyId;

  @JsonProperty("default_hierarchy_id")
  private Integer defaultHierarchyId;

  @JsonProperty("default_geoMap_id")
  private Integer defaultGeoMapId;

  @JsonProperty("default_static_dashboard_id")
  private Integer defaultStaticDashboardId;

  @JsonProperty("default_mib_id")
  private List<DefaultModel> defaultMIBId;

  @JsonProperty("default_snmp_id")
  private List<DefaultModel> defaultSNMPId;

  @JsonProperty("sysrole_data")
  private JsonNode sysRoleData;

  @JsonProperty("system_attached")
  private JsonNode systemAttached;

  @JsonProperty("type")
  private String type;

  @JsonProperty("remarks")
  private String remarks;
}
