package com.crl.nms.model;

import com.crl.nms.vo.LinkDataGoJsVo;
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
public class GroupTopologyResponseModel {

    String groupId;

    String groupName;

    List<GroupTopologyNeKeyResponseModel> neKeyDetails;

    List<LinkDataGoJsVo> linkDetails;

}
