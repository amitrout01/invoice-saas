package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.service.ReportService;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportRestController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @GetMapping("/profit-loss")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfitLoss() {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        return ResponseEntity.ok(ResponseUtil.success("P&L fetched", reportService.getProfitAndLoss(user)));
    }

    @GetMapping("/gstr-1")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getGstr1() {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        return ResponseEntity.ok(ResponseUtil.success("GSTR-1 report fetched", reportService.getGstr1Report(user)));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getLowStock() {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        return ResponseEntity.ok(ResponseUtil.success("Low stock alert fetched", reportService.getLowStockReport(user)));
    }
}
