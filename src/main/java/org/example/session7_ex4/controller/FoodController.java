package org.example.session7_ex4.controller;

import org.example.session7_ex4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.File; import java.io.IOException; import java.util.*;

@Controller
@RequestMapping("/merchant/food")
public class FoodController {
    private static List<Food> foodList = new ArrayList<>();
    @ModelAttribute("categories") public List<String> populateCategories() { return Arrays.asList("Khai vị", "Món chính"); }

    @GetMapping("/add") public String showAddForm(Model model) { model.addAttribute("food", new Food()); return "food-add"; }

    @PostMapping("/add")
    public String addFood(@ModelAttribute("food") Food food, @RequestParam("image") MultipartFile file,
                          RedirectAttributes ra, Model model) {
        if (file.isEmpty()) { model.addAttribute("error", "Thiếu ảnh!"); return "food-add"; }
        try {
            File dir = new File("C:/RikkeiFood_Temp/"); if (!dir.exists()) dir.mkdirs();
            String uniqueName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            File dest = new File(dir, uniqueName); file.transferTo(dest);

            food.setId(UUID.randomUUID().toString()); food.setImagePath(dest.getAbsolutePath());
            foodList.add(food);

            ra.addFlashAttribute("success", "Thêm thành công!");
            return "redirect:/merchant/food/detail?id=" + food.getId();
        } catch (IOException e) { return "food-add"; }
    }

    @GetMapping("/detail")
    public String detail(@RequestParam("id") String id, Model model) {
        for (Food f : foodList) { if (f.getId().equals(id)) { model.addAttribute("foodDetail", f); return "food-detail"; } }
        return "redirect:/merchant/food/add";
    }
}