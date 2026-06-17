package com.crl.nms.repository;

import com.crl.nms.databases.LocationData;
import com.crl.nms.databases.LocationDataPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LocationDataRepo extends JpaRepository<LocationData, LocationDataPK> {

    List<LocationData> findByLineId(int lineId);

    List<LocationData> findByGeomapType(Short geoMapType);
}
