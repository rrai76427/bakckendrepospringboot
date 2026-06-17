package com.crl.nms.model;

import com.crl.nms.databases.NmsNeTypes;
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
public class DeviceTypeJsonReader {

    List<NmsNeTypes> deviceType;
}
