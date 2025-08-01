package com.example.cabbooking.entity;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "drivers")
@Data
public class Driver {
    @Id
    @Column(name = "driver_id")
    private Integer driverId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "driver_id")
    private User user;

    @Column(name = "license_number", nullable = false, unique = true)
    private String licenseNumber;

    @Column(name = "license_image_url", nullable = false)
    private String licenseImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @OneToOne(mappedBy = "driver", cascade = CascadeType.ALL)
    private Vehicle vehicle;
}