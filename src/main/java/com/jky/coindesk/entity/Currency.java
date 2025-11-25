package com.jky.coindesk.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CURRENCY")
@Data
public class Currency {

    @Id
    @Column(name = "CODE", length = 10)
    private String code;

    @Column(name = "CHINESE_NAME", nullable = false, length = 50)
    private String chineseName;
}
