package com.crl.nms.vo;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlarmViewDataVO {

    private List<AlarmViewVO> data;

    String total;

    String type;

    String remarks;
}
