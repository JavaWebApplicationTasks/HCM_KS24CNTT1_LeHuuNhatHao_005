package com.attractionmanagement.hcm_ks24cntt1_lehuunhathao_005.controller;

import com.attractionmanagement.hcm_ks24cntt1_lehuunhathao_005.model.Attraction;
import com.attractionmanagement.hcm_ks24cntt1_lehuunhathao_005.service.AttractionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

@Controller
@RequestMapping(value = {"/", "/attractions"})
public class AttractionController {

    @Autowired
    private AttractionService service;

    @GetMapping
    public String listAttractions(Model model) {
        List<Attraction> list = service.findAll();
        model.addAttribute("attractions", list);
        return "list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("attraction", new Attraction());
        return "add";
    }

    // Load dữ liệu cũ lên form để Sửa
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Attraction attraction = service.findById(id);
        if (attraction == null) {
            return "redirect:/attractions";
        }
        model.addAttribute("attraction", attraction);
        return "add"; // Tái sử dụng giao diện add.html
    }

    // Xóa dữ liệu
    @GetMapping("/delete/{id}")
    public String deleteAttraction(@PathVariable("id") Long id) {
        service.deleteById(id);
        return "redirect:/attractions";
    }

    // Xử lý chung cho cả Thêm mới và Sửa
    @PostMapping("/save")
    public String saveAttraction(@Valid @ModelAttribute("attraction") Attraction attraction,
                                 BindingResult bindingResult,
                                 @RequestParam(value = "imageFile", required = false) MultipartFile file,
                                 HttpServletRequest request) {

        // Nếu có lỗi Validation, trả về form và giữ nguyên dữ liệu
        if (bindingResult.hasErrors()) {
            return "add";
        }

        // Xử lý Upload file ảnh
        if (file != null && !file.isEmpty()) {
            try {
                String uploadDirPath = request.getServletContext().getRealPath("/uploads/");
                File uploadDir = new File(uploadDirPath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                File destination = new File(uploadDirPath + File.separator + fileName);
                file.transferTo(destination);

                attraction.setCoverImage(fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            // Trường hợp Sửa nhưng không upload ảnh mới -> Giữ lại ảnh cũ
            if (attraction.getId() != null) {
                Attraction existing = service.findById(attraction.getId());
                if (existing != null) {
                    attraction.setCoverImage(existing.getCoverImage());
                }
            }
        }

        service.save(attraction);
        return "redirect:/attractions";
    }
}