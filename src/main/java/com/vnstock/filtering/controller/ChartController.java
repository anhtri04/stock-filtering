package com.vnstock.filtering.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ChartController {
    
    @GetMapping("/charts/{symbol}")
    public String showChart(@PathVariable String symbol, 
                           @RequestParam(defaultValue = "daily") String timeframe,
                           Model model) {
        model.addAttribute("symbol", symbol);
        model.addAttribute("timeframe", timeframe);
        return "chart";
    }
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
}
