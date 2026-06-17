package com.crl.nms.model;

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
public class Alarms {

    private List<String> itemsAlarms;

    private String userName;

    private String neKey;

    private String desc;

    private String severity;

    private String notify;

    private String tagNo;

    private String newdesc;

    private String trapoid;
}
