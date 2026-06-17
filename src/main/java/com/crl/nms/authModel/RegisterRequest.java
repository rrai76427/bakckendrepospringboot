package com.crl.nms.authModel;

import com.crl.nms.databases.SysRoleMenuConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

  private String firstname;

  private String lastname;

  private String email;

  private String password;

  private SysRoleMenuConfig role;

  private Short userStatus;
}
