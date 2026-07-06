package com.transport.co2.service;

import com.transport.co2.domain.entity.Planning;
import com.transport.co2.dto.ChartDataPointDto;
import com.transport.co2.dto.ChartResponse;
import com.transport.co2.dto.DashboardFilterRequest;
import com.transport.co2.dto.DashboardKpiResponse;
import com.transport.co2.dto.KpiCardDto;
import com.transport.co2.dto.PlanningMetrics;
import com.transport.co2.repository.PlanningRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PlanningRepository planningRepository;
    private final EmissionParameterService emissionParameterService;
    private final Co2CalculationService co2CalculationService;

    @Transactional(readOnly = true)
    public DashboardKpiResponse getKpis(DashboardFilterRequest filter) {
        DashboardFilterRequest resolved = resolveFilter(filter);
        List<PlanningMetrics> current = loadMetrics(resolved);
        List<PlanningMetrics> previous = loadMetrics(previousPeriodFilter(resolved));

        AggregatedMetrics currentAgg = aggregate(current);
        AggregatedMetrics previousAgg = aggregate(previous);

        return DashboardKpiResponse.builder()
                .kpis(Arrays.asList(
                        kpi("CO2 Total", tonnes(currentAgg.getTotalCo2Kg()), "tonnes",
                                changePercent(currentAgg.getTotalCo2Kg(), previousAgg.getTotalCo2Kg())),
                        kpi("CO2 / km", currentAgg.getCo2PerKm(), "kg CO2/km",
                                changePercent(currentAgg.getCo2PerKm(), previousAgg.getCo2PerKm())),
                        kpi("Taux moyen de remplissage", currentAgg.getAverageFillRate(), "%",
                                changePercent(currentAgg.getAverageFillRate(), previousAgg.getAverageFillRate())),
                        kpi("Employes transportes", BigDecimal.valueOf(currentAgg.getTotalEmployees()), "employes",
                                changePercent(
                                        BigDecimal.valueOf(currentAgg.getTotalEmployees()),
                                        BigDecimal.valueOf(previousAgg.getTotalEmployees())))))
                .build();
    }

    @Transactional(readOnly = true)
    public ChartResponse getEmissionsByCircuit(DashboardFilterRequest filter, int limit) {
        List<PlanningMetrics> metrics = loadMetrics(resolveFilter(filter));
        List<ChartDataPointDto> data = metrics.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getPlanning().getCircuit().getName(),
                        Collectors.reducing(BigDecimal.ZERO, PlanningMetrics::getCo2Kg, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .map(e -> ChartDataPointDto.builder().label(e.getKey()).value(e.getValue()).build())
                .collect(Collectors.toList());
        return ChartResponse.builder().chartType("emissions-by-circuit").data(data).build();
    }

    @Transactional(readOnly = true)
    public ChartResponse getEmissionsByAgency(DashboardFilterRequest filter) {
        List<PlanningMetrics> metrics = loadMetrics(resolveFilter(filter));
        List<ChartDataPointDto> data = metrics.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getPlanning().getAgency().getName(),
                        Collectors.reducing(BigDecimal.ZERO, PlanningMetrics::getCo2Kg, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> ChartDataPointDto.builder().label(e.getKey()).value(e.getValue()).build())
                .collect(Collectors.toList());
        return ChartResponse.builder().chartType("emissions-by-agency").data(data).build();
    }

    @Transactional(readOnly = true)
    public ChartResponse getEmissionsByShift(DashboardFilterRequest filter) {
        List<PlanningMetrics> metrics = loadMetrics(resolveFilter(filter));
        BigDecimal total = metrics.stream()
                .map(PlanningMetrics::getCo2Kg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ChartDataPointDto> data = metrics.stream()
                .collect(Collectors.groupingBy(
                        m -> m.getPlanning().getShift(),
                        Collectors.reducing(BigDecimal.ZERO, PlanningMetrics::getCo2Kg, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().name()))
                .map(e -> {
                    BigDecimal percent = total.compareTo(BigDecimal.ZERO) == 0
                            ? BigDecimal.ZERO
                            : e.getValue()
                                    .multiply(BigDecimal.valueOf(100))
                                    .divide(total, 2, RoundingMode.HALF_UP);
                    return ChartDataPointDto.builder()
                            .label(e.getKey().getLabel())
                            .value(percent)
                            .build();
                })
                .collect(Collectors.toList());
        return ChartResponse.builder().chartType("emissions-by-shift").data(data).build();
    }

    @Transactional(readOnly = true)
    public ChartResponse getMonthlyEvolution(DashboardFilterRequest filter) {
        DashboardFilterRequest resolved = resolveFilter(filter);
        LocalDate rangeStart = resolved.getStartDate().minusMonths(5).withDayOfMonth(1);
        DashboardFilterRequest extended = DashboardFilterRequest.builder()
                .startDate(rangeStart)
                .endDate(resolved.getEndDate())
                .agencyId(resolved.getAgencyId())
                .circuitId(resolved.getCircuitId())
                .vehicleType(resolved.getVehicleType())
                .shift(resolved.getShift())
                .build();

        Map<YearMonth, BigDecimal> byMonth = new LinkedHashMap<YearMonth, BigDecimal>();
        for (int i = 0; i < 6; i++) {
            YearMonth month = YearMonth.from(rangeStart).plusMonths(i);
            byMonth.put(month, BigDecimal.ZERO);
        }

        for (PlanningMetrics metric : loadMetrics(extended)) {
            YearMonth month = YearMonth.from(metric.getPlanning().getPlanningDate());
            BigDecimal current = byMonth.get(month);
            byMonth.put(month, current.add(metric.getCo2Kg()));
        }

        List<ChartDataPointDto> data = byMonth.entrySet().stream()
                .map(e -> ChartDataPointDto.builder()
                        .label(e.getKey().getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH))
                        .value(e.getValue())
                        .build())
                .collect(Collectors.toList());

        return ChartResponse.builder().chartType("monthly-evolution").data(data).build();
    }

    private List<PlanningMetrics> loadMetrics(DashboardFilterRequest filter) {
        List<Planning> planningRecords = planningRepository.findFiltered(
                filter.getStartDate(),
                filter.getEndDate(),
                filter.getAgencyId(),
                filter.getCircuitId(),
                filter.getVehicleType(),
                filter.getShift());
        return planningRecords.stream()
                .map(emissionParameterService::computeMetrics)
                .collect(Collectors.toList());
    }

    private DashboardFilterRequest resolveFilter(DashboardFilterRequest filter) {
        if (filter != null && filter.getStartDate() != null && filter.getEndDate() != null) {
            return filter;
        }
        return DashboardFilterRequest.defaultMonth(LocalDate.of(2025, 5, 31));
    }

    private DashboardFilterRequest previousPeriodFilter(DashboardFilterRequest current) {
        long days = current.getEndDate().toEpochDay() - current.getStartDate().toEpochDay() + 1;
        LocalDate previousEnd = current.getStartDate().minusDays(1);
        LocalDate previousStart = previousEnd.minusDays(days - 1);
        return DashboardFilterRequest.builder()
                .startDate(previousStart)
                .endDate(previousEnd)
                .agencyId(current.getAgencyId())
                .circuitId(current.getCircuitId())
                .vehicleType(current.getVehicleType())
                .shift(current.getShift())
                .build();
    }

    private AggregatedMetrics aggregate(List<PlanningMetrics> metrics) {
        if (metrics.isEmpty()) {
            return new AggregatedMetrics(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
        }
        BigDecimal totalCo2 = metrics.stream()
                .map(PlanningMetrics::getCo2Kg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDistance = metrics.stream()
                .map(PlanningMetrics::getDistanceKm)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgFillRate = metrics.stream()
                .map(PlanningMetrics::getFillRatePercent)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(metrics.size()), 2, RoundingMode.HALF_UP);
        int totalEmployees = metrics.stream()
                .mapToInt(m -> m.getPlanning().getEmployeeCount())
                .sum();
        BigDecimal co2PerKm = totalDistance.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : co2CalculationService.calculateCo2PerKm(totalCo2, totalDistance);
        return new AggregatedMetrics(totalCo2, co2PerKm, avgFillRate, totalEmployees);
    }

    private BigDecimal tonnes(BigDecimal co2Kg) {
        return co2Kg.divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
    }

    private KpiCardDto kpi(String label, BigDecimal value, String unit, BigDecimal changePercent) {
        return KpiCardDto.builder()
                .label(label)
                .value(value)
                .unit(unit)
                .changePercent(changePercent)
                .build();
    }

    private BigDecimal changePercent(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP);
    }

    private static final class AggregatedMetrics {

        private final BigDecimal totalCo2Kg;
        private final BigDecimal co2PerKm;
        private final BigDecimal averageFillRate;
        private final int totalEmployees;

        private AggregatedMetrics(
                BigDecimal totalCo2Kg,
                BigDecimal co2PerKm,
                BigDecimal averageFillRate,
                int totalEmployees) {
            this.totalCo2Kg = totalCo2Kg;
            this.co2PerKm = co2PerKm;
            this.averageFillRate = averageFillRate;
            this.totalEmployees = totalEmployees;
        }

        private BigDecimal getTotalCo2Kg() {
            return totalCo2Kg;
        }

        private BigDecimal getCo2PerKm() {
            return co2PerKm;
        }

        private BigDecimal getAverageFillRate() {
            return averageFillRate;
        }

        private int getTotalEmployees() {
            return totalEmployees;
        }
    }
}
