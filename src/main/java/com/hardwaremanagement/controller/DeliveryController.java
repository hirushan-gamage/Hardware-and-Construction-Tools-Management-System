package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.DeliveryDTO;
import com.hardwaremanagement.model.Delivery;
import com.hardwaremanagement.model.enums.DeliveryStatus;
import com.hardwaremanagement.service.DeliveryService;
import com.hardwaremanagement.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final SaleService saleService;

    public DeliveryController(DeliveryService deliveryService, SaleService saleService) {
        this.deliveryService = deliveryService;
        this.saleService = saleService;
    }

    @GetMapping("/deliveries")
    public String listDeliveries(@RequestParam(required = false) DeliveryStatus status, Model model) {
        if (status != null) {
            model.addAttribute("deliveries", deliveryService.findByStatus(status));
        } else {
            model.addAttribute("deliveries", deliveryService.findAll());
        }
        model.addAttribute("selectedStatus", status);
        return "deliveries/list";
    }

    @GetMapping("/deliveries/new/{saleId}")
    public String newDeliveryForm(@PathVariable Long saleId, Model model) {
        model.addAttribute("sale", saleService.findById(saleId));
        DeliveryDTO dto = new DeliveryDTO();
        dto.setSaleId(saleId);
        model.addAttribute("deliveryDTO", dto);
        return "deliveries/form";
    }

    @PostMapping("/deliveries/new/{saleId}")
    public String createDelivery(@PathVariable Long saleId, @Valid @ModelAttribute DeliveryDTO deliveryDTO,
                                 BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("sale", saleService.findById(saleId));
            return "deliveries/form";
        }
        deliveryDTO.setSaleId(saleId);
        deliveryService.save(deliveryDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Delivery created successfully");
        return "redirect:/deliveries";
    }

    @GetMapping("/deliveries/edit/{id}")
    public String editDeliveryForm(@PathVariable Long id, Model model) {
        Delivery delivery = deliveryService.findById(id);
        DeliveryDTO dto = DeliveryDTO.builder()
                .id(delivery.getId())
                .saleId(delivery.getSale().getId())
                .deliveryPerson(delivery.getDeliveryPerson())
                .driverPhone(delivery.getDriverPhone())
                .driverLicenseNumber(delivery.getDriverLicenseNumber())
                .driverVehiclePlate(delivery.getDriverVehiclePlate())
                .deliveryAddress(delivery.getDeliveryAddress())
                .distanceKm(delivery.getDistanceKm())
                .weightKg(delivery.getWeightKg())
                .scheduledDate(delivery.getScheduledDate())
                .notes(delivery.getNotes())
                .build();
        model.addAttribute("deliveryDTO", dto);
        model.addAttribute("sale", delivery.getSale());
        return "deliveries/form";
    }

    @PostMapping("/deliveries/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam DeliveryStatus status,
                                RedirectAttributes redirectAttributes) {
        deliveryService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Delivery status updated");
        return "redirect:/deliveries/" + id;
    }

    @GetMapping("/deliveries/{id}")
    public String deliveryDetail(@PathVariable Long id, Model model) {
        model.addAttribute("delivery", deliveryService.findById(id));
        return "deliveries/detail";
    }

    @GetMapping("/delivery/track/{id}")
    public String trackDelivery(@PathVariable Long id, Model model) {
        Delivery delivery = deliveryService.findById(id);
        model.addAttribute("delivery", delivery);
        return "delivery/track";
    }
}
