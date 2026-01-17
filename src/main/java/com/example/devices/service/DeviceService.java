package com.example.devices.service;

import com.example.devices.domain.Device;
import com.example.devices.domain.DeviceState;
import com.example.devices.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class DeviceService {

 private final DeviceRepository deviceRepository;

 public DeviceService(DeviceRepository deviceRepository) {
  this.deviceRepository = deviceRepository;
 }

 public Device createDevice(Device device) {
  device.setId(UUID.randomUUID());
  device.setCreationTime(Instant.now());
  return deviceRepository.save(device);
 }

 public Optional<Device> getDeviceById(UUID id) {
  return deviceRepository.findById(id);
 }

 public List<Device> getAllDevices() {
  return deviceRepository.findAll();
 }

 public List<Device> getDevicesByBrand(String brand) {
  return deviceRepository.findByBrand(brand);
 }

 public List<Device> getDevicesByState(DeviceState state) {
  return deviceRepository.findByState(state);
 }

 public void deleteDevice(UUID id) {
  Device device = deviceRepository.findById(id)
          .orElseThrow(() -> new IllegalArgumentException("Device not found: " + id));

  if (device.getState() == DeviceState.IN_USE) {
   throw new IllegalStateException("Cannot delete a device that is in use");
  }

  deviceRepository.delete(device);
 }

 public Device updateDevice(Device updatedDevice) {
  Device existing = deviceRepository.findById(updatedDevice.getId())
          .orElseThrow(() -> new IllegalArgumentException("Device not found: " + updatedDevice.getId()));

  // Validate creationTime cannot be updated
  updatedDevice.setCreationTime(existing.getCreationTime());

  // Name and brand cannot be updated if device is in use
  if (existing.getState() == DeviceState.IN_USE) {
   if (!existing.getName().equals(updatedDevice.getName()) ||
           !existing.getBrand().equals(updatedDevice.getBrand())) {
    throw new IllegalStateException("Cannot update name or brand while device is in use");
   }
  }

  // Copy other fields
  existing.setName(updatedDevice.getName());
  existing.setBrand(updatedDevice.getBrand());
  existing.setState(updatedDevice.getState());

  return deviceRepository.save(existing);
 }

}