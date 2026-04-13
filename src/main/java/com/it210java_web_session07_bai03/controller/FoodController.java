package com.it210java_web_session07_bai03.controller;

import com.it210java_web_session07_bai03.Model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Controller
@RequestMapping("/food")
public class FoodController {

    private static List<Food> foodList = new ArrayList<>();

    // Categories dùng chung
    @ModelAttribute("categories")
    public List<String> getCategories() {
        return Arrays.asList("Khai vị", "Món chính", "Đồ uống", "Tráng miệng");
    }

    // Hiển thị form
    @GetMapping("/add")
    public String showForm(Model model) {
        model.addAttribute("food", new Food());
        return "food/add";
    }

    // Xử lý submit
    @PostMapping("/add")
    public String addFood(@ModelAttribute Food food,
                          @RequestParam("image") MultipartFile file,
                          Model model) {

        // 1. Check file rỗng
        if (file.isEmpty()) {
            model.addAttribute("error", "Vui lòng chọn ảnh!");
            return "food/add";
        }

        // 2. Check định dạng file
        String fileName = file.getOriginalFilename();
        if (fileName == null ||
                !(fileName.endsWith(".jpg") || fileName.endsWith(".png") || fileName.endsWith(".jpeg"))) {
            model.addAttribute("error", "Chỉ chấp nhận file ảnh (.jpg, .png, .jpeg)");
            return "food/add";
        }

        // 3. Check giá
        if (food.getPrice() < 0) {
            model.addAttribute("error", "Giá phải >= 0");
            return "food/add";
        }

        // 4. Lưu file
        try {
            String uploadDir = "C:/RikkeiFood_Temp/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String filePath = uploadDir + fileName;
            file.transferTo(new File(filePath));

            food.setImagePath(filePath);

        } catch (IOException e) {
            e.printStackTrace();
            model.addAttribute("error", "Lỗi upload file");
            return "food/add";
        }

        // 5. Lưu vào list
        foodList.add(food);

        // 6. In console
        System.out.println("=== MÓN VỪA THÊM ===");
        System.out.println("Tên: " + food.getName());
        System.out.println("Danh mục: " + food.getCategory());
        System.out.println("Giá: " + food.getPrice());
        System.out.println("Ảnh: " + food.getImagePath());
        System.out.println("Tổng số món: " + foodList.size());

        model.addAttribute("message", "Thêm thành công!");
        model.addAttribute("food", new Food());

        return "food/add";
    }
}