package com.crl.nms.databases;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "batch_step_execution")
@SequenceGenerator(name = "batch_step_execution_seq", sequenceName = "batch_step_execution_seq", allocationSize = 1)
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchStepExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "batch_step_execution_seq")
    @Column(name = "step_execution_id")
    private Long stepExecutionId;

    @Version
    private Long version;

    @Column(name = "step_name", nullable = false, length = 100)
    private String stepName;

    @Column(name = "job_execution_id", nullable = false)
    private Long jobExecutionId;

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "status", length = 10)
    private String status;

    @Column(name = "commit_count")
    private Long commitCount;

    @Column(name = "read_count")
    private Long readCount;

    @Column(name = "filter_count")
    private Long filterCount;

    @Column(name = "write_count")
    private Long writeCount;

    @Column(name = "read_skip_count")
    private Long readSkipCount;

    @Column(name = "write_skip_count")
    private Long writeSkipCount;

    @Column(name = "process_skip_count")
    private Long processSkipCount;

    @Column(name = "rollback_count")
    private Long rollbackCount;

    @Column(name = "exit_code", length = 2500)
    private String exitCode;

    @Column(name = "exit_message", length = 2500)
    private String exitMessage;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @JoinColumn(name = "job_execution_id", referencedColumnName = "job_execution_id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private BatchJobExecution batchJobExecution;

}
