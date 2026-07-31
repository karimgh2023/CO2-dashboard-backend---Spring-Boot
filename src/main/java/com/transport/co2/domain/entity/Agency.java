package com.transport.co2.domain.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Immutable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Immutable
@Table(name = "agency")
@Getter
@Setter
@NoArgsConstructor
public class Agency {

    @Id
    @Column(name = "agencyId")
    private Long agencyId;

    @Column(name = "name")
    private String name;

    @Column(name = "deleted")
    private Boolean deleted;

    public boolean isActive() {
        return deleted == null || !deleted;
    }
}
