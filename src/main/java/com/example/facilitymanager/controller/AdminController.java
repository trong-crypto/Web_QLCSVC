package com.example.facilitymanager.controller;

import com.example.facilitymanager.model.DTO.FloorDTO;
import com.example.facilitymanager.model.entity.*;
import com.example.facilitymanager.model.enums.*;
import com.example.facilitymanager.security.CustomUserDetails;
import com.example.facilitymanager.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private BuildingService buildingService;
    @Autowired private FloorService floorService;
    @Autowired private RoomService roomService;
    @Autowired private DeviceService deviceService;
    @Autowired private UserService userService;
    @Autowired private BookingService bookingService;
    @Autowired private DeviceReportService deviceReportService;



    // Dashboard với các thống kê
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalAssets = deviceService.countAll();
        long availableRooms = roomService.countByStatus(RoomStatus.AVAILABLE);
        long maintenanceRooms = roomService.countByStatus(RoomStatus.MAINTENANCE);
        long inUseRooms = roomService.countByStatus(RoomStatus.IN_USE);

        model.addAttribute("totalAssets", totalAssets);
        model.addAttribute("availableRooms", availableRooms);
        model.addAttribute("maintenanceRooms", maintenanceRooms);
        model.addAttribute("inUseRooms", inUseRooms);
        return "admin/dashboard";
    }

    // ==================== Building CRUD ====================
    @GetMapping("/buildings")
    public String listBuildings(Model model) {
        model.addAttribute("buildings", buildingService.findAll());
        return "admin/buildings";
    }

    @GetMapping("/buildings/add")
    public String addBuildingForm(Model model) {
        model.addAttribute("building", new Building());
        return "admin/building_form";
    }

    @GetMapping("/buildings/edit/{id}")
    public String editBuildingForm(@PathVariable Integer id, Model model) {
        model.addAttribute("building", buildingService.findById(id).orElse(null));
        return "admin/building_form";
    }

    @PostMapping("/buildings/save")
    public String saveBuilding(@ModelAttribute Building building, RedirectAttributes redirectAttributes) {
        try {
            buildingService.save(building);
            redirectAttributes.addFlashAttribute("success", "Thêm / cập nhật tòa nhà thành công!");
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("Duplicate entry") && e.getMessage().contains("'buildings.code'")) {
                redirectAttributes.addFlashAttribute("error", "Mã tòa nhà đã tồn tại. Vui lòng nhập mã khác.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Lỗi dữ liệu: " + e.getMessage());
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/buildings";
    }

    @GetMapping("/buildings/delete/{id}")
    public String deleteBuilding(@PathVariable Integer id) {
        buildingService.deleteById(id);
        return "redirect:/admin/buildings";
    }

    // ==================== Floor CRUD ====================
    @GetMapping("/floors")
    public String listFloors(Model model) {
        model.addAttribute("floors", floorService.findAll());
        model.addAttribute("buildings", buildingService.findAll());
        return "admin/floors";
    }

    @GetMapping("/floors/add")
    public String addFloorForm(Model model) {
        model.addAttribute("floor", new Floor());
        model.addAttribute("buildings", buildingService.findAll());
        return "admin/floor_form";
    }

    @GetMapping("/floors/edit/{id}")
    public String editFloorForm(@PathVariable Integer id, Model model) {
        model.addAttribute("floor", floorService.findById(id).orElse(null));
        model.addAttribute("buildings", buildingService.findAll());
        return "admin/floor_form";
    }

    @PostMapping("/floors/save")
    public String saveFloor(@ModelAttribute Floor floor, RedirectAttributes redirectAttributes) {
        try {
            floorService.save(floor);
            redirectAttributes.addFlashAttribute("success", "Thêm / cập nhật tầng thành công!");
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("Duplicate entry") && e.getMessage().contains("unique_building_floor")) {
                redirectAttributes.addFlashAttribute("error", "Số tầng này đã tồn tại trong tòa nhà. Vui lòng chọn số tầng khác.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Lỗi dữ liệu: " + e.getMessage());
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/floors";
    }

    @GetMapping("/floors/delete/{id}")
    public String deleteFloor(@PathVariable Integer id) {
        floorService.deleteById(id);
        return "redirect:/admin/floors";
    }

    @GetMapping("/rooms/floors")
    @ResponseBody
    public List<FloorDTO> getFloorsByBuilding(@RequestParam Integer buildingId) {
        return floorService.findByBuildingId(buildingId).stream()
                .map(f -> new FloorDTO(f.getId(), f.getFloorNumber(), f.getName()))
                .collect(Collectors.toList());
    }
    // ==================== Room CRUD ====================
    @GetMapping("/rooms")
    public String listRooms(Model model) {
        model.addAttribute("rooms", roomService.findAll());
        model.addAttribute("floors", floorService.findAll());
        return "admin/rooms";
    }

    @GetMapping("/rooms/add")
    public String addRoomForm(Model model) {
        model.addAttribute("room", new Room());
        model.addAttribute("floors", floorService.findAll());
        return "admin/room_form";
    }

    @GetMapping("/rooms/edit/{id}")
    public String editRoomForm(@PathVariable Integer id, Model model) {
        model.addAttribute("room", roomService.findById(id).orElse(null));
        model.addAttribute("floors", floorService.findAll());
        return "admin/room_form";
    }

    @PostMapping("/rooms/save")
    public String saveRoom(@ModelAttribute Room room, RedirectAttributes redirectAttributes) {
        try {
            if (room.getId() == null) {
                room.setStatus(RoomStatus.AVAILABLE);  // mặc định
            }
            roomService.save(room);
            redirectAttributes.addFlashAttribute("success", "Lưu phòng thành công!");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: Mã phòng đã tồn tại trong tầng này.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/rooms";
    }

    @GetMapping("/rooms/delete/{id}")
    public String deleteRoom(@PathVariable Integer id) {
        roomService.deleteById(id);
        return "redirect:/admin/rooms";
    }

    // ==================== Device CRUD ====================
    @GetMapping("/devices")
    public String listDevices(Model model) {
        model.addAttribute("devices", deviceService.findAll());
        model.addAttribute("rooms", roomService.findAll());
        return "admin/devices";
    }

    // Hiển thị form thêm thiết bị (có chọn tòa nhà, tầng, phòng)
    @GetMapping("/devices/add")
    public String addDeviceForm(Model model) {
        model.addAttribute("buildings", buildingService.findAll());
        return "admin/add_device";
    }


    // AJAX lấy danh sách phòng theo floorId
    @GetMapping("/devices/rooms")
    @ResponseBody
    public List<Room> getRoomsByFloor(@RequestParam Integer floorId) {
        return roomService.findByFloorId(floorId);
    }

    // Xử lý lưu nhiều thiết bị
    @PostMapping("/devices/save-multiple")
    public String saveMultipleDevices(@RequestParam Integer roomId,
                                      @RequestParam String deviceNames, // mỗi dòng là một tên
                                      RedirectAttributes redirectAttributes) {
        try {
            Room room = roomService.findById(roomId).orElse(null);
            if (room == null) {
                redirectAttributes.addFlashAttribute("error", "Phòng không tồn tại");
                return "redirect:/admin/devices/add";
            }
            String[] lines = deviceNames.split("\\r?\\n");
            int count = 0;
            for (String line : lines) {
                String name = line.trim();
                if (!name.isEmpty()) {
                    Device device = new Device();
                    device.setName(name);
                    device.setRoom(room);
                    device.setStatus(DeviceStatus.AVAILABLE); // mặc định sẵn sàng
                    deviceService.save(device);
                    count++;
                }
            }
            redirectAttributes.addFlashAttribute("success", "Đã thêm " + count + " thiết bị vào phòng " + room.getRoomCode());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/devices";
    }

    @GetMapping("/devices/edit/{id}")
    public String editDeviceForm(@PathVariable Integer id, Model model) {
        model.addAttribute("device", deviceService.findById(id));
        model.addAttribute("rooms", roomService.findAll());
        return "admin/device_form";
    }

    @PostMapping("/devices/save")
    public String saveDevice(@ModelAttribute Device device) {
        deviceService.save(device);
        return "redirect:/admin/devices";
    }

    @GetMapping("/devices/delete/{id}")
    public String deleteDevice(@PathVariable Integer id) {
        deviceService.deleteById(id);
        return "redirect:/admin/devices";
    }

    // ==================== User management ====================
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @GetMapping("/users/add")
    public String addUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user_form";
    }

    @GetMapping("/users/edit/{id}")
    public String editUserForm(@PathVariable Integer id, Model model) {
        model.addAttribute("user", userService.findById(id).orElse(null));
        return "admin/user_form";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user) {
        userService.save(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Integer id) {
        userService.deleteById(id);
        return "redirect:/admin/users";
    }

    // ==================== Device reports ====================
    @GetMapping("/device-reports")
    public String listDeviceReports(Model model) {
        model.addAttribute("reports", deviceReportService.findAll());
        return "admin/device_reports";
    }

    @PostMapping("/device-reports/{reportId}/update")
    public String updateDeviceReport(@PathVariable Integer reportId,
                                     @RequestParam String adminNote,
                                     @RequestParam DeviceStatus newDeviceStatus,
                                     RedirectAttributes redirectAttributes) {
        try {
            RoomStatus newRoomStatus = (newDeviceStatus == DeviceStatus.AVAILABLE) ? RoomStatus.AVAILABLE : RoomStatus.MAINTENANCE;
            deviceReportService.resolveReport(reportId, adminNote, newDeviceStatus, newRoomStatus);
            redirectAttributes.addFlashAttribute("success", "Cập nhật báo hỏng thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/device-reports";
    }

    // ==================== Bookings management ====================
    @GetMapping("/bookings")
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingService.findByStatus(BookingStatus.PENDING));
        return "admin/bookings";
    }

    @PostMapping("/bookings/{bookingId}/update")
    public String updateBooking(@PathVariable Integer bookingId,
                                @RequestParam BookingStatus status,
                                @RequestParam(required = false) String rejectionReason) {
        bookingService.updateStatus(bookingId, status, rejectionReason);
        return "redirect:/admin/bookings";
    }
}