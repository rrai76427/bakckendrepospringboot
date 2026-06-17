package com.crl.nms.repository;

import com.crl.nms.databases.NmsInfoEvents;
import com.crl.nms.databases.NmsInfoEventsPK;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsInfoEventRepo extends JpaRepository<NmsInfoEvents, NmsInfoEventsPK>, JpaSpecificationExecutor<NmsInfoEvents> {

    List<NmsInfoEvents> findBynekey(String nekey);
}
