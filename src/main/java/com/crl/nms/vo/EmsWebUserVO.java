package com.crl.nms.vo;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmsWebUserVO {

    private Integer id;

    private String firstname;

    private String lastname;

    private String email;

    private String contactNo;

    private String gender;

    private Short userStatus;

}
