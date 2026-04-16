package com.example.facilitymanager.controller;

import com.example.facilitymanager.model.entity.*;
import com.example.facilitymanager.model.enums.BookingStatus;
import com.example.facilitymanager.model.enums.ReportStatus;
import com.example.facilitymanager.model.enums.RoomStatus;
import com.example.facilitymanager.security.CustomUserDetails;
import com.example.facilitymanager.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired private BuildingService buildingService;
    @Autowired private FloorService floorService;
    @Autowired private RoomService roomService;
    @Autowired private DeviceService deviceService;
    @Autowired private BookingService bookingService;
    @Autowired private DeviceReportService deviceReportService;

    private User getLoggedUser(Authentication authentication) {
        return ((CustomUserDetails) authentication.getPrincipal()).getUser();
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = getLoggedUser(authentication);

        long totalAssets = deviceService.countAll(); // tổng tài sản toàn hệ thống
        long availableRooms = roomService.countByStatus(RoomStatus.AVAILABLE);

        // Số yêu cầu đặt phòng đang chờ của user này
        long pendingBookings = bookingService.findByUser(user.getId()).stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .count();

        // Số báo hỏng đang chờ của user này
        long pendingReports = deviceReportService.findByUser(user.getId()).stream()
                .filter(r -> r.getStatus() == ReportStatus.PENDING)
                .count();

        model.addAttribute("totalAssets", totalAssets);
        model.addAttribute("availableRooms", availableRooms);
        model.addAttribute("pendingBookings", pendingBookings);
        model.addAttribute("pendingReports", pendingReports);

        return "user/dashboard";
    }

    @GetMapping("/buildings")
    public String listBuildings(Model model) {
        model.addAttribute("buildings", buildingService.findAll());
        return "user/buildings";
    }

    @GetMapping("/buildings/{buildingId}/floors")
    public String listFloors(@PathVariable Integer buildingId, Model model) {
        model.addAttribute("floors", floorService.findByBuildingId(buildingId));
        model.addAttribute("buildingId", buildingId);
        return "user/floors";
    }

    @GetMapping("/floors/{floorId}/rooms")
    public String listRooms(@PathVariable Integer floorId, Model model) {

        Floor floor = floorService.findById(floorId).orElse(null) ;
        if(floor == null){
            return "redirect:/user/buildings" ;
        }
        model.addAttribute("rooms", roomService.findByFloorId(floorId));
        model.addAttribute("floorId", floorId);
        model.addAttribute("buildingId" , floor.getBuilding().getId()) ;
        return "user/rooms";
    }

    // ✅ ĐÃ SỬA: thêm room vào model
    @GetMapping("/rooms/{roomId}/devices")
    public String listDevices(@PathVariable Integer roomId, Model model) {
        Room room = roomService.findById(roomId).orElse(null);
        if (room == null) {
            return "redirect:/user/dashboard";
        }
        model.addAttribute("devices", deviceService.findByRoomId(roomId));
        model.addAttribute("room", room);
        return "user/devices";
    }

    @GetMapping("/devices/{deviceId}/report")
    public String showReportForm(@PathVariable Integer deviceId, Model model) {
        Device device = deviceService.findById(deviceId);
        if (device == null) {
            return "redirect:/user/dashboard";
        }
        model.addAttribute("device", device);
        return "user/report_device";
    }

    @PostMapping("/devices/report")
    public String submitReport(@RequestParam Integer deviceId,
                               @RequestParam String description,
                               Authentication authentication) {
        User user = getLoggedUser(authentication);
        deviceReportService.createReport(user, deviceId, description);
        Device device = deviceService.findById(deviceId);
        if (device != null && device.getRoom() != null) {
            return "redirect:/user/rooms/" + device.getRoom().getId() + "/devices";
        }
        return "redirect:/user/dashboard";
    }

    @GetMapping("/rooms/{roomId}/book")
    public String showBookingForm(@PathVariable Integer roomId, Model model) {
        Room room = roomService.findById(roomId).orElse(null) ;
        if (room == null) {
            return "redirect:/user/dashboard";
        }
        Floor floor = room.getFloor();
        if (floor == null) {
            return "redirect:/user/dashboard";
        }
        model.addAttribute("room" , room) ;
        model.addAttribute("roomId", roomId);
        model.addAttribute("floorId", floor.getId());
        return "user/booking_form";
    }

    @PostMapping("/rooms/book")
    public String createBooking(@RequestParam Integer roomId,
                                @RequestParam String purpose,
                                @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startTime,
                                @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endTime,
                                Authentication authentication,
                                Model model) {
        User user = getLoggedUser(authentication);
        Room room = roomService.findById(roomId).orElse(null);
        if (room == null) {
            model.addAttribute("error", "Phòng không tồn tại");
            model.addAttribute("roomId", roomId);
            return "user/booking_form";
        }
        String error = bookingService.createBooking(user, roomId, purpose, startTime, endTime);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("roomId", roomId);
            return "user/booking_form";
        }
        return "redirect:/user/floors/" + room.getFloor().getId() + "/rooms";
    }

    @GetMapping("/bookings")
    public String bookingHistory(Authentication authentication, Model model) {
        User user = getLoggedUser(authentication);
        model.addAttribute("bookings", bookingService.findByUser(user.getId()));
        return "user/booking_history";
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    public String cancelBooking(@PathVariable Integer bookingId, Authentication authentication) {
        User user = getLoggedUser(authentication);
        bookingService.cancelBooking(bookingId, user.getId());
        return "redirect:/user/bookings";
    }

    @GetMapping("/reports")
    public String reportHistory(Authentication authentication, Model model) {
        User user = getLoggedUser(authentication);
        model.addAttribute("reports", deviceReportService.findByUser(user.getId()));
        return "user/report_history";
    }
}