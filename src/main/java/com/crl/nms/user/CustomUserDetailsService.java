package com.crl.nms.user;

import com.crl.nms.databases.SysRoleMenuConfig;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<EmsWebUser> optionalUser = userRepository.findByEmail(username);
        if (optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }

        EmsWebUser user = optionalUser.get();
        Collection<GrantedAuthority> authorities = getAuthorities(user);

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }

    private Collection<GrantedAuthority> getAuthorities(EmsWebUser user) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        SysRoleMenuConfig role = user.getRole();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRole()));
        authorities.add(new SimpleGrantedAuthority("READ"));
        authorities.add(new SimpleGrantedAuthority("WRITE"));
        authorities.add(new SimpleGrantedAuthority("UPDATE"));
        authorities.add(new SimpleGrantedAuthority("DELETE"));
        authorities.add(new SimpleGrantedAuthority("EXECUTE"));
        authorities.add(new SimpleGrantedAuthority("ADMINISTER"));
        authorities.add(new SimpleGrantedAuthority("CREATE"));
        authorities.add(new SimpleGrantedAuthority("MANAGE"));
        authorities.add(new SimpleGrantedAuthority("VIEW"));
        authorities.add(new SimpleGrantedAuthority("APPROVE"));
        authorities.add(new SimpleGrantedAuthority("REJECT"));
        return authorities;
    }
}
