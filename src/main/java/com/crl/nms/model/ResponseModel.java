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
public class ResponseModel {

    String remarks;

    String type;

    List<ResponseInfoModel> data;
}
