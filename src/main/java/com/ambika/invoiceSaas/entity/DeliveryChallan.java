package com.ambika.invoiceSaas.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "delivery_challans", uniqueConstraints = {
    @UniqueConstraint(name = "uk_challan_user_number", columnNames = {"user_id", "challan_number"})
})
public class DeliveryChallan extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "challan_number", nullable = false)
    private String challanNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "challan_date", nullable = false)
    private LocalDate challanDate;

    @Column(name = "dispatch_mode")
    private String dispatchMode; // Courier, Transport, Hand Delivery

    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "status")
    private String status = "DISPATCHED"; // DISPATCHED, DELIVERED, INVOICED

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "deliveryChallan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryChallanItem> items = new ArrayList<>();

    public DeliveryChallan() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getChallanNumber() { return challanNumber; }
    public void setChallanNumber(String challanNumber) { this.challanNumber = challanNumber; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public LocalDate getChallanDate() { return challanDate; }
    public void setChallanDate(LocalDate challanDate) { this.challanDate = challanDate; }

    public String getDispatchMode() { return dispatchMode; }
    public void setDispatchMode(String dispatchMode) { this.dispatchMode = dispatchMode; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<DeliveryChallanItem> getItems() { return items; }
    public void setItems(List<DeliveryChallanItem> items) { this.items = items; }

    public void addItem(DeliveryChallanItem item) {
        items.add(item);
        item.setDeliveryChallan(this);
    }
}
