package com.youthmarket.delivery;

import com.youthmarket.user.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "delivery_person_profiles")
public class DeliveryPersonProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "national_id_number", length = 80)
    private String nationalIdNumber;

    @Column(name = "vehicle_type", length = 50)
    private String vehicleType = "MOTORCYCLE";

    @Column(name = "plate_number", length = 40)
    private String plateNumber;

    @Column(nullable = false, length = 80)
    private String city = "Addis Ababa";

    @Column(name = "sub_city", length = 80)
    private String subCity;

    @Column(name = "is_available", nullable = false)
    private boolean available = true;

    @Column(name = "is_verified", nullable = false)
    private boolean verified = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getNationalIdNumber() { return nationalIdNumber; }
    public void setNationalIdNumber(String nationalIdNumber) { this.nationalIdNumber = nationalIdNumber; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getSubCity() { return subCity; }
    public void setSubCity(String subCity) { this.subCity = subCity; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}
