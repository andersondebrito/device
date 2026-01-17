package com.example.devices.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "devices")
public class Device {
 @Id @GeneratedValue(strategy = GenerationType.UUID)
 private UUID id;
 @Column(nullable=false) private String name;
 @Column(nullable=false) private String brand;
 @Enumerated(EnumType.STRING) @Column(nullable=false)
 private DeviceState state;
 @Column(nullable=false, updatable=false)
 private Instant creationTime;

 @PrePersist
 void pre() {
   if (creationTime == null) creationTime = Instant.now();
   if (state == null) state = DeviceState.AVAILABLE;
 }

 public UUID getId(){return id;}
 public void setId(UUID id){this.id=id;}
 public String getName(){return name;}
 public void setName(String name){this.name=name;}
 public String getBrand(){return brand;}
 public void setBrand(String brand){this.brand=brand;}
 public DeviceState getState(){return state;}
 public void setState(DeviceState state){this.state=state;}
 public Instant getCreationTime(){return creationTime;}
 public void setCreationTime(Instant instant) {this.creationTime = instant;}
}
