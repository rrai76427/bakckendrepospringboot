package com.crl.nms.repository;

import com.crl.nms.databases.NmsTrapRepository;
import com.crl.nms.databases.NmsTrapRepositoryPK;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsTrapRepositoryRepo extends JpaRepository<NmsTrapRepository, NmsTrapRepositoryPK>{
    
    List<NmsTrapRepository> findByname(String name);

    List<NmsTrapRepository> findByAlarmIdAndNameAndType(short alarmId, String name, short type);
}
