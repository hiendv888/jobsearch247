package vn.yotel.jobsearch247.core.jpa;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "scanner_node")
@Data
public class NodeScan implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "node_id")
    private String nodeId;

    private Integer status;

    @Column(columnDefinition = "text")
    private String description;

    @Transient
    private Integer amountAccActive;

    @Transient
    private Integer amountAccRunning;

    public NodeScan() {
    }
}
