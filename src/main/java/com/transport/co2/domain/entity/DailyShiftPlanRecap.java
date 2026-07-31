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
@Table(name = "daily_shift_plan_recap")
@Getter
@Setter
@NoArgsConstructor
public class DailyShiftPlanRecap {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "agencyId")
    private Long agencyId;

    @Column(name = "agencyName")
    private String agencyName;

    @Column(name = "navRouteId")
    private Long navRouteId;

    @Column(name = "navRoute")
    private String navRoute;

    @Column(name = "daydate")
    private Long daydate;

    @Column(name = "nbreOfEmployees")
    private Integer nbreOfEmployees;

    @Column(name = "numberOfMiniBuses")
    private Integer numberOfMiniBuses;

    @Column(name = "numberOfStandardBuses")
    private Integer numberOfStandardBuses;

    @Column(name = "shiftStart")
    private String shiftStart;

    @Column(name = "shiftEnd")
    private String shiftEnd;

    @Column(name = "orgId")
    private Long orgId;

    public int getStandardBusCount() {
        return numberOfStandardBuses == null ? 0 : numberOfStandardBuses;
    }

    public int getMiniBusCount() {
        return numberOfMiniBuses == null ? 0 : numberOfMiniBuses;
    }

    public int getEmployeeCount() {
        return nbreOfEmployees == null ? 0 : nbreOfEmployees;
    }

    public int getTotalBusCount() {
        return getStandardBusCount() + getMiniBusCount();
    }
}
