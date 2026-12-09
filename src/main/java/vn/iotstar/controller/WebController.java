package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("activePage", "home");
        return "home";
    }

    @GetMapping("/admin/categories")
    public String categories(Model model) {
        model.addAttribute("activePage", "categories");
        return "categories";
    }

    @GetMapping("/admin/products")
    public String products(Model model) {
        model.addAttribute("activePage", "products");
        return "products";
    }

    @GetMapping("/rest/categories")
    public String restCategories(Model model) {
        model.addAttribute("activePage", "rest-categories");
        return "rest-categories";
    }

    @GetMapping("/rest/products")
    public String restProducts(Model model) {
        model.addAttribute("activePage", "rest-products");
        return "rest-products";
    }
}
