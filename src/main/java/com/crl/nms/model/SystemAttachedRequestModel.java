package com.crl.nms.model;

import lombok.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SystemAttachedRequestModel {

    String emailId;

    String userId;

    List<String> systemList;

    List<String> locationList;

}
