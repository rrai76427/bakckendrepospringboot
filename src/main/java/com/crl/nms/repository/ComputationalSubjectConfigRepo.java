package com.crl.nms.repository;

import com.crl.nms.databases.ComputationalSubjectConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface ComputationalSubjectConfigRepo extends JpaRepository<ComputationalSubjectConfig, Integer> {

    List<ComputationalSubjectConfig> findByParameterId(Integer parameterId);
}
