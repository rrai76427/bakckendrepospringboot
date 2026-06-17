package com.crl.nms.databases;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "batch_job_execution")
@SequenceGenerator(name = "batch_job_execution_seq", sequenceName = "batch_job_execution_seq", allocationSize = 1)
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchJobExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "batch_job_execution_seq")
    @Column(name = "job_execution_id", nullable = false)
    private Long jobExecutionId;

    @Column(name = "version")
    private Long version;

    @Column(name = "job_instance_id", nullable = false)
    private Long jobInstanceId;

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "status", length = 10)
    private String status;

    @Column(name = "exit_code", length = 2500)
    private String exitCode;

    @Column(name = "exit_message", length = 2500)
    private String exitMessage;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

}