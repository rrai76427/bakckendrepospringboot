package com.crl.nms.user;

import com.crl.nms.databases.SysRoleMenuConfig;
import com.crl.nms.token.Token;
import jakarta.persistence.*;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Getter
@Table(name = "ems_web_user")
public class EmsWebUser implements UserDetails {

  @Id
  @GeneratedValue
  private Integer id;

  private String firstname;

  private String lastname;

  @Column(name = "email", unique = true, nullable = false)
  private String email;

  private String password;

  private String contactNo;

  private String gender;

  private Short userStatus;

  @Temporal(TemporalType.TIMESTAMP)
  private Date lastLoginTimeStamp;

  @Temporal(TemporalType.TIMESTAMP)
  private Date lastLogOutTimeStamp;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "role_id", referencedColumnName = "role_id")
  private SysRoleMenuConfig role;

  @OneToMany(mappedBy = "user")
  private List<Token> tokens;

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {

    return List.of(new SimpleGrantedAuthority(role.getRole()));
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return email;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }
}
