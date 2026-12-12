package com.manoj.tasksmr.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A person who can approve MRs (TU step). Inactive approvers are hidden from the MR picker. */
@Entity
@Table(name = "approvers")
@Getter
@Setter
@NoArgsConstructor
public class Approver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "user_name", nullable = false)
    private String userName;

    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
