package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.Supplier;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.SupplierRepository;
import com.ambika.invoiceSaas.request.SupplierRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.SupplierResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SupplierService {

    private static final Logger logger = LoggerFactory.getLogger(SupplierService.class);

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    public ApiResponse<SupplierResponse> createSupplier(SupplierRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Creating supplier: {} for user: {}", request.getSupplierName(), user != null ? user.getEmail() : "anonymous");

        Supplier supplier = new Supplier();
        supplier.setUser(user);
        supplier.setSupplierName(request.getSupplierName());
        supplier.setCompanyName(request.getCompanyName());
        supplier.setMobile(request.getMobile());
        supplier.setEmail(request.getEmail());
        supplier.setGstNumber(request.getGstNumber());
        supplier.setPanNumber(request.getPanNumber());
        supplier.setAddress(request.getAddress());
        supplier.setCity(request.getCity());
        supplier.setState(request.getState());
        supplier.setPinCode(request.getPinCode());
        supplier.setBankName(request.getBankName());
        supplier.setAccountNumber(request.getAccountNumber());
        supplier.setIfscCode(request.getIfscCode());

        Supplier saved = supplierRepository.save(supplier);
        return ResponseUtil.created("Supplier created successfully", mapToResponse(saved));
    }

    public ApiResponse<List<SupplierResponse>> getAllSuppliers() {
        User user = securityContextUtil.getLoggedInUser();
        List<Supplier> suppliers = user != null ? supplierRepository.findByUser(user) : supplierRepository.findAll();
        List<SupplierResponse> responses = suppliers.stream().map(this::mapToResponse).collect(Collectors.toList());
        return ResponseUtil.success("Suppliers retrieved successfully", responses);
    }

    public ApiResponse<SupplierResponse> getSupplierById(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Supplier> opt = user != null ? supplierRepository.findByIdAndUser(id, user) : supplierRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseUtil.notFound("Supplier not found with ID: " + id);
        }
        return ResponseUtil.success("Supplier details", mapToResponse(opt.get()));
    }

    public ApiResponse<SupplierResponse> updateSupplier(Long id, SupplierRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Supplier> opt = user != null ? supplierRepository.findByIdAndUser(id, user) : supplierRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseUtil.notFound("Supplier not found with ID: " + id);
        }

        Supplier supplier = opt.get();
        supplier.setSupplierName(request.getSupplierName());
        supplier.setCompanyName(request.getCompanyName());
        supplier.setMobile(request.getMobile());
        supplier.setEmail(request.getEmail());
        supplier.setGstNumber(request.getGstNumber());
        supplier.setPanNumber(request.getPanNumber());
        supplier.setAddress(request.getAddress());
        supplier.setCity(request.getCity());
        supplier.setState(request.getState());
        supplier.setPinCode(request.getPinCode());
        supplier.setBankName(request.getBankName());
        supplier.setAccountNumber(request.getAccountNumber());
        supplier.setIfscCode(request.getIfscCode());

        Supplier saved = supplierRepository.save(supplier);
        return ResponseUtil.success("Supplier updated successfully", mapToResponse(saved));
    }

    public ApiResponse<Void> deleteSupplier(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Supplier> opt = user != null ? supplierRepository.findByIdAndUser(id, user) : supplierRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseUtil.notFound("Supplier not found with ID: " + id);
        }
        supplierRepository.delete(opt.get());
        return ResponseUtil.success("Supplier deleted successfully", null);
    }

    public SupplierResponse mapToResponse(Supplier s) {
        SupplierResponse res = new SupplierResponse();
        res.setId(s.getId());
        res.setSupplierName(s.getSupplierName());
        res.setCompanyName(s.getCompanyName());
        res.setMobile(s.getMobile());
        res.setEmail(s.getEmail());
        res.setGstNumber(s.getGstNumber());
        res.setPanNumber(s.getPanNumber());
        res.setAddress(s.getAddress());
        res.setCity(s.getCity());
        res.setState(s.getState());
        res.setPinCode(s.getPinCode());
        res.setBankName(s.getBankName());
        res.setAccountNumber(s.getAccountNumber());
        res.setIfscCode(s.getIfscCode());
        res.setBalanceDue(s.getBalanceDue());
        res.setStatus(s.getStatus());
        return res;
    }
}
