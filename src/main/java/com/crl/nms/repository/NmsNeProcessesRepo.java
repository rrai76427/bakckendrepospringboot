package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeProcesses;
import com.crl.nms.databases.NmsNeProcessesPK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * @author Sneha Prajapati
 */
@Repository
public interface NmsNeProcessesRepo extends JpaRepository<NmsNeProcesses, NmsNeProcessesPK>, JpaSpecificationExecutor<NmsNeProcesses> {

    List<NmsNeProcesses> findByNmsNeProcessesPKNekeyAndProcnoLessThanEqual(String nekey, Integer procno);

    List<NmsNeProcesses> findByNmsNeProcessesPKNekeyAndProcnoGreaterThan(String nekey, Integer procno);

    List<NmsNeProcesses> findByNmsNeProcessesPKNekey(String nekey);

    @Query(value = """
            SELECT\s
                np.procname ,
                nd.ne_desc,
                nnt.ne_desc,
                np.cpu_percent,\s
                np.mem_percent\s
            FROM\s
                nms_ne_processes np
            JOIN\s
                nms_ne_detail nd ON np.nekey = nd.nekey
            join
            \tnms_ne_types nnt on nnt.ne_type = nd.ne_type\s
            LIMIT :limit OFFSET :offset ;
            """, nativeQuery = true)
    List<List<Object>> getPaginatedProcessLoad(Integer limit, Integer offset);


    @Query(value = """
            UPDATE nms_ne_processes as nnp
            SET procstate= :procState , procstatus= :procStatus\s
            FROM nms_ne_processes
            WHERE nnp.nekey= :nekey\s""",
            nativeQuery = true)
    @Transactional
    @Modifying
    void updateProcessByNekey(Short procState, Short procStatus, String nekey);
}
