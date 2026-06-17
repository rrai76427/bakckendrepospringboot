package  com.crl.nms.databases;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.*;
import lombok.*;

/**
 *
 * @author ashwinimehta
 */
@Entity
@Table(name = "ENTERPRISE_PARAM_TEMPLATE")
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EnterpriseParamTemplate implements Serializable {

    private static final long serialVersionUID = 1L;

    @EmbeddedId
    protected EnterpriseParamTemplatePK enterpriseParamTemplatePK;

    @Column(name = "NE_TYPE")
    private Short neType;

    @Column(name = "UPDATED_ON")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedOn;
}
