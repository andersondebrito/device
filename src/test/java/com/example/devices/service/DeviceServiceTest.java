package com.example.devices.service;

import com.example.devices.domain.Device;
import com.example.devices.domain.DeviceState;
import com.example.devices.repository.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private DeviceService deviceService;

    private Device device1;
    private Device device2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        device1 = new Device();
        device1.setId(UUID.randomUUID());
        device1.setName("Device One");
        device1.setBrand("BrandA");
        device1.setState(DeviceState.AVAILABLE);
        device1.setCreationTime(Instant.now());

        device2 = new Device();
        device2.setId(UUID.randomUUID());
        device2.setName("Device Two");
        device2.setBrand("BrandB");
        device2.setState(DeviceState.IN_USE);
        device2.setCreationTime(Instant.now());
    }

    @Test
    void testCreateDevice() {
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Device newDevice = new Device();
        newDevice.setName("New Device");
        newDevice.setBrand("BrandC");
        newDevice.setState(DeviceState.AVAILABLE);

        Device created = deviceService.createDevice(newDevice);

        assertNotNull(created.getId());
        assertNotNull(created.getCreationTime());
        assertEquals("New Device", created.getName());
        verify(deviceRepository, times(1)).save(any(Device.class));
    }

    @Test
    void testGetDeviceById() {
        when(deviceRepository.findById(device1.getId())).thenReturn(Optional.of(device1));

        Optional<Device> found = deviceService.getDeviceById(device1.getId());
        assertTrue(found.isPresent());
        assertEquals(device1.getId(), found.get().getId());
    }

    @Test
    void testGetAllDevices() {
        when(deviceRepository.findAll()).thenReturn(Arrays.asList(device1, device2));

        List<Device> devices = deviceService.getAllDevices();
        assertEquals(2, devices.size());
    }

    @Test
    void testGetDevicesByBrand() {
        when(deviceRepository.findByBrand("BrandA")).thenReturn(List.of(device1));

        List<Device> devices = deviceService.getDevicesByBrand("BrandA");
        assertEquals(1, devices.size());
        assertEquals("BrandA", devices.get(0).getBrand());
    }

    @Test
    void testGetDevicesByState() {
        when(deviceRepository.findByState(DeviceState.IN_USE)).thenReturn(List.of(device2));

        List<Device> devices = deviceService.getDevicesByState(DeviceState.IN_USE);
        assertEquals(1, devices.size());
        assertEquals(DeviceState.IN_USE, devices.get(0).getState());
    }

    @Test
    void testDeleteDeviceAvailable() {
        when(deviceRepository.findById(device1.getId())).thenReturn(Optional.of(device1));

        deviceService.deleteDevice(device1.getId());

        verify(deviceRepository, times(1)).delete(device1);
    }

    @Test
    void testDeleteDeviceInUseThrows() {
        when(deviceRepository.findById(device2.getId())).thenReturn(Optional.of(device2));

        Exception ex = assertThrows(IllegalStateException.class, () -> deviceService.deleteDevice(device2.getId()));
        assertTrue(ex.getMessage().contains("Cannot delete a device that is in use"));
    }

    @Test
    void testUpdateDeviceNameBrandAvailable() {
        when(deviceRepository.findById(device1.getId())).thenReturn(Optional.of(device1));
        when(deviceRepository.save(device1)).thenReturn(device1);

        Device updated = new Device();
        updated.setId(device1.getId());
        updated.setName("Updated Name");
        updated.setBrand("Updated Brand");
        updated.setState(DeviceState.AVAILABLE);

        Device result = deviceService.updateDevice(updated);

        assertEquals("Updated Name", result.getName());
        assertEquals("Updated Brand", result.getBrand());
    }

    @Test
    void testUpdateDeviceNameBrandInUseThrows() {
        when(deviceRepository.findById(device2.getId())).thenReturn(Optional.of(device2));

        Device updated = new Device();
        updated.setId(device2.getId());
        updated.setName("New Name");
        updated.setBrand("New Brand");
        updated.setState(DeviceState.IN_USE);

        Exception ex = assertThrows(IllegalStateException.class, () -> deviceService.updateDevice(updated));
        assertTrue(ex.getLocalizedMessage().contains("Cannot update name or brand while device is in use"));
    }
}
