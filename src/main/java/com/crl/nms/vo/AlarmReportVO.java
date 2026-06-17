package com.crl.nms.vo;

import java.util.List;
import com.crl.nms.model.AlarmReport;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlarmReportVO {

    private List<AlarmReport> data;

    private String errorMsg;
}
