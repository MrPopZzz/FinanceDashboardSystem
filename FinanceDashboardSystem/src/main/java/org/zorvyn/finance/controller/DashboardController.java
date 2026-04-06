package org.zorvyn.finance.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zorvyn.finance.dto.response.DashboardResponse;
import org.zorvyn.finance.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard")
@PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
public class DashboardController extends BaseController {

	private final DashboardService dashboardService;
	
	public ResponseEntity<DashboardResponse> getSummary() {
		return ResponseEntity.ok(dashboardService.getSummary());
	}
}
