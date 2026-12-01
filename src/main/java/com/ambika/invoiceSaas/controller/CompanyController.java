package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.request.CompanyRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.CompanyResponse;
import com.ambika.invoiceSaas.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @GetMapping("/company")
    public String companyPage() {
        if (companyService.hasCompany()) {
            return "redirect:/add_company";
        }
        return "company/no_company";
    }

    @GetMapping("/add_company")
    public String addCompanyPage() {
        return "company/add_company";
    }

    @PostMapping("/company/save")
    public String saveCompanyForm(@ModelAttribute CompanyRequest request) {
        companyService.saveOrUpdateCompany(request);
        return "redirect:/dashboard";
    }

    @ResponseBody
    @PostMapping("/api/v1/company/logo")
    public ResponseEntity<ApiResponse<String>> uploadCompanyLogo(@RequestBody java.util.Map<String, String> body) {
        String logoData = body.get("logoData");
        if (logoData == null || logoData.isBlank()) {
            return ResponseEntity.badRequest().body(com.ambika.invoiceSaas.util.ResponseUtil.badRequest("No image data provided"));
        }
        companyService.updateLogo(logoData);
        return ResponseEntity.ok(com.ambika.invoiceSaas.util.ResponseUtil.success("Logo uploaded successfully", logoData));
    }

    @ResponseBody
    @PostMapping("/api/v1/company/signature")
    public ResponseEntity<ApiResponse<String>> uploadCompanySignature(@RequestBody java.util.Map<String, String> body) {
        String sigData = body.get("signatureData");
        if (sigData == null || sigData.isBlank()) {
            return ResponseEntity.badRequest().body(com.ambika.invoiceSaas.util.ResponseUtil.badRequest("No signature data provided"));
        }
        companyService.updateSignature(sigData);
        return ResponseEntity.ok(com.ambika.invoiceSaas.util.ResponseUtil.success("Signature uploaded successfully", sigData));
    }

    @ResponseBody
    @PostMapping("/api/v1/company")
    public ResponseEntity<ApiResponse<CompanyResponse>> saveCompanyApi(@Valid @RequestBody CompanyRequest request) {
        ApiResponse<CompanyResponse> response = companyService.saveOrUpdateCompany(request);
        return ResponseEntity.ok(response);
    }

    @ResponseBody
    @GetMapping("/api/v1/company")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyApi() {
        ApiResponse<CompanyResponse> response = companyService.getCompany();
        return ResponseEntity.ok(response);
    }
}
