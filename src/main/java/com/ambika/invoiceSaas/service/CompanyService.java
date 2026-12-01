package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.Company;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.CompanyRepository;
import com.ambika.invoiceSaas.request.CompanyRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.CompanyResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CompanyService {

    private static final Logger logger = LoggerFactory.getLogger(CompanyService.class);

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @CacheEvict(value = "companyProfile", key = "#root.target.getCurrentUserEmail()")
    public ApiResponse<CompanyResponse> saveOrUpdateCompany(CompanyRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseUtil.unauthorized("User is not authenticated");
        }

        logger.info("Saving company details for user: {}", user.getEmail());

        Company company = companyRepository.findByUser(user).orElse(new Company());
        company.setUser(user);
        company.setCompanyName(request.getCompanyName());
        company.setMobileNumber(request.getMobileNumber());
        company.setPanNumber(request.getPanNumber());
        company.setCity(request.getCity());
        company.setState(request.getState());
        company.setGstNumber(request.getGstNumber());
        company.setAddress(request.getAddress());
        company.setAccountNo(request.getAccountNo());
        company.setIfsc(request.getIfsc());
        company.setBankName(request.getBankName());
        company.setUpiId(request.getUpiId());
        if (request.getLogoUrl() != null && !request.getLogoUrl().isBlank()) {
            company.setLogoUrl(request.getLogoUrl());
        }
        if (request.getSignatureUrl() != null && !request.getSignatureUrl().isBlank()) {
            company.setSignatureUrl(request.getSignatureUrl());
        }

        Company saved = companyRepository.save(company);
        return ResponseUtil.success("Company saved successfully", mapToResponse(saved));
    }

    @Cacheable(value = "companyProfile", key = "#root.target.getCurrentUserEmail()")
    public ApiResponse<CompanyResponse> getCompany() {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseUtil.unauthorized("User is not authenticated");
        }

        Optional<Company> companyOpt = companyRepository.findByUser(user);
        if (companyOpt.isEmpty()) {
            return ResponseUtil.notFound("No company registered for this user");
        }

        return ResponseUtil.success("Company details retrieved", mapToResponse(companyOpt.get()));
    }

    @CacheEvict(value = "companyProfile", key = "#root.target.getCurrentUserEmail()")
    public void updateLogo(String logoData) {
        User user = securityContextUtil.getLoggedInUser();
        if (user != null) {
            Company company = companyRepository.findByUser(user).orElse(new Company());
            company.setUser(user);
            company.setLogoUrl(logoData);
            companyRepository.save(company);
        }
    }

    @CacheEvict(value = "companyProfile", key = "#root.target.getCurrentUserEmail()")
    public void updateSignature(String sigData) {
        User user = securityContextUtil.getLoggedInUser();
        if (user != null) {
            Company company = companyRepository.findByUser(user).orElse(new Company());
            company.setUser(user);
            company.setSignatureUrl(sigData);
            companyRepository.save(company);
        }
    }

    public String getCurrentUserEmail() {
        User user = securityContextUtil.getLoggedInUser();
        return user != null ? user.getEmail() : "anonymous";
    }

    public boolean hasCompany() {
        User user = securityContextUtil.getLoggedInUser();
        return user != null && companyRepository.findByUser(user).isPresent();
    }

    private CompanyResponse mapToResponse(Company company) {
        CompanyResponse res = new CompanyResponse();
        res.setId(company.getId());
        res.setCompanyName(company.getCompanyName());
        res.setMobileNumber(company.getMobileNumber());
        res.setPanNumber(company.getPanNumber());
        res.setCity(company.getCity());
        res.setState(company.getState());
        res.setGstNumber(company.getGstNumber());
        res.setAddress(company.getAddress());
        res.setAccountNo(company.getAccountNo());
        res.setIfsc(company.getIfsc());
        res.setBankName(company.getBankName());
        res.setUpiId(company.getUpiId());
        res.setLogoUrl(company.getLogoUrl());
        res.setSignatureUrl(company.getSignatureUrl());
        return res;
    }
}
