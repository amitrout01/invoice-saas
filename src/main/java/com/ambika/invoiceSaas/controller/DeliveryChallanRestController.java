package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.service.DeliveryChallanService;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/delivery-challans")
public class DeliveryChallanRestController {

    @Autowired
    private DeliveryChallanService deliveryChallanService;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getDeliveryChallans() {
        return ResponseUtil.success("Delivery Challans fetched", deliveryChallanService.getChallansForUser());
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createDeliveryChallan(@RequestBody Map<String, Object> body) {
        Long customerId = Long.valueOf(body.get("customerId").toString());
        String dispatchMode = (String) body.get("dispatchMode");
        String vehicleNumber = (String) body.get("vehicleNumber");
        String notes = (String) body.get("notes");
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");

        return deliveryChallanService.createChallan(customerId, dispatchMode, vehicleNumber, notes, items);
    }
}
