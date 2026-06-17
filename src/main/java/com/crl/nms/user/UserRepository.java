package com.crl.nms.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<EmsWebUser, Integer>, JpaSpecificationExecutor<EmsWebUser> {

  Optional<EmsWebUser> findByEmail(String email);

}
