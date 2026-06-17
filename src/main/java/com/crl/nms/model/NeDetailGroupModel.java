package com.crl.nms.model;

import com.crl.nms.vo.NodeDataGoJsVo;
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
public class NeDetailGroupModel {

    String groupName;
    List<NodeDataGoJsVo> neDetailsList;
}
