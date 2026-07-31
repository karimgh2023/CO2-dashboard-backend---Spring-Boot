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
@Table(name = "navigation_route")
@Getter
@Setter
@NoArgsConstructor
public class NavigationRoute {

    @Id
    @Column(name = "pathId")
    private Long pathId;

    @Column(name = "pathReference")
    private String pathReference;

    @Column(name = "numberOfKilometers")
    private Double numberOfKilometers;

    @Column(name = "agencyId")
    private Long agencyId;

    @Column(name = "deleted")
    private Boolean deleted;

    public boolean isActive() {
        return deleted == null || !deleted;
    }
}
