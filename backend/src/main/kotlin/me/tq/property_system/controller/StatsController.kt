package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.service.MonthlyFeeStats
import me.tq.property_system.service.OverviewStats
import me.tq.property_system.service.RepairStatusStats
import me.tq.property_system.service.StatsService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Statistics", description = "统计数据接口")
@RestController
@RequestMapping("/stats")
@SecurityRequirement(name = "bearerAuth")
class StatsController(private val statsService: StatsService) {

    @Operation(summary = "Get Overview Stats")
    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    fun getOverview(): ResponseEntity<OverviewStats> =
        ResponseEntity.ok(statsService.getOverview())

    @Operation(summary = "Get Monthly Fee Stats")
    @GetMapping("/fees")
    @PreAuthorize("hasRole('ADMIN')")
    fun getMonthlyFeeStats(): ResponseEntity<List<MonthlyFeeStats>> =
        ResponseEntity.ok(statsService.getMonthlyFeeStats())

    @Operation(summary = "Get Repair Status Stats")
    @GetMapping("/repairs")
    @PreAuthorize("hasRole('ADMIN')")
    fun getRepairStatusStats(): ResponseEntity<List<RepairStatusStats>> =
        ResponseEntity.ok(statsService.getRepairStatusStats())
}
