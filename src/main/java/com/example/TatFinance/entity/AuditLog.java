package com.example.TatFinance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String level;

    private String entityName;

    private Long entityId;

    private String operationType;

    @Column(length = 1000)
    private String message;

    @Column(length = 2000)
    private String context;

    private String username;

    private LocalDateTime createdAt;

    @Column(length = 2000)
    private String stackTraceShort;
}
