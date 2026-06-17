package com.crl.nms.messages;

import com.crl.nms.vo.NmsNeProcessesVO;
import lombok.*;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Setter
@Builder
public class ProcessInfo {

    String ipAddress;

    String message_type;

    List<NmsNeProcessesVO> processes_list;
}
