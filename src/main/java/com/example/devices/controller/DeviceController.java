package com.example.devices.controller;

import com.example.devices.domain.Device;
import com.example.devices.domain.DeviceState;
import com.example.devices.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

 private final DeviceService deviceService;

 public DeviceController(DeviceService deviceService) {
  this.deviceService = deviceService;
 }

 @PostMapping
 public ResponseEntity<Device> createDevice(@RequestBody Device device) {
  Device created = deviceService.createDevice(device);
  return ResponseEntity.status(HttpStatus.CREATED).body(created);
 }

 @GetMapping("/{id}")
 public ResponseEntity<Device> getDeviceById(@PathVariable UUID id) {
  return deviceService.getDeviceById(id)
          .map(ResponseEntity::ok)
          .orElse(ResponseEntity.notFound().build());
 }

 @GetMapping
 public List<Device> getAllDevices() {
  return deviceService.getAllDevices();
 }

 @GetMapping("/brand/{brand}")
 public List<Device> getDevicesByBrand(@PathVariable String brand) {
  return deviceService.getDevicesByBrand(brand);
 }

 @GetMapping("/state/{state}")
 public List<Device> getDevicesByState(@PathVariable DeviceState state) {
  return deviceService.getDevicesByState(state);
 }

 @DeleteMapping("/{id}")
 public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
  try {
   deviceService.deleteDevice(id);
   return ResponseEntity.noContent().build();
  } catch (IllegalStateException ex) {
   return ResponseEntity.status(HttpStatus.CONFLICT).build();
  } catch (IllegalArgumentException ex) {
   return ResponseEntity.notFound().build();
  }
 }

 @PutMapping("/{id}")
 public ResponseEntity<Device> updateDevice(@PathVariable UUID id, @RequestBody Device device) {
  if (!id.equals(device.getId())) {
   return ResponseEntity.badRequest().build();
  }

  try {
   Device updated = deviceService.updateDevice(device);
   return ResponseEntity.ok(updated);
  } catch (IllegalStateException ex) {
   return ResponseEntity.status(HttpStatus.CONFLICT).build();
  } catch (IllegalArgumentException ex) {
   return ResponseEntity.notFound().build();
  }
 }
}
