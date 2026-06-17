package com.crl.nms.token;

import java.util.List;
import java.util.Optional;
import com.crl.nms.user.EmsWebUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TokenRepository extends JpaRepository<Token, Integer> {

  @Query(value = """
      select t from Token t inner join EmsWebUser u\s
      on t.user.id = u.id\s
      where u.id = :id and (t.expired = false or t.revoked = false)\s
      """)
  List<Token> findAllValidTokenByUser(Integer id);

  Optional<Token> findByToken(String token);

  @Query(value = "DELETE FROM token t WHERE t.user_id = ?1", nativeQuery = true)
  void deleteByUserId(Integer user);

  void deleteByUser(EmsWebUser user);

  @Query(value = "SELECT * FROM token t where t.expired = false", nativeQuery = true)
  List<Token> findAllValidToken();
}
