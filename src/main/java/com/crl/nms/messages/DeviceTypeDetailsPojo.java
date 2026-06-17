package com.crl.nms.messages;

import com.crl.nms.model.AlarmDataModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DeviceTypeDetailsPojo {

    String                    locationName;

    String                    locationId;

    List<DeviceTypeDataPojo>  deviceTypeData;

    List<Map<String, String>> alarmTypeData;

    List<AlarmDataModel>      recentAlarms;
}
