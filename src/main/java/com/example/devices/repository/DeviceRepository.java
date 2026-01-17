package com.example.devices.repository;

import com.example.devices.domain.Device;
import com.example.devices.domain.DeviceState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DeviceRepository extends JpaRepository<Device, UUID> {
 List<Device> findByBrand(String brand);
 List<Device> findByState(DeviceState state);
}
