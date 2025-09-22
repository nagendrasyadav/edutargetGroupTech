package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "seq_generator")
@Getter @Setter
public class SeqGeneratorEntity {
    @Id
    @Column(name = "seq_name", length = 100)
    private String seqName;

    @Column(name = "lastvalue", nullable = false)
    private Long lastvalue;
}
