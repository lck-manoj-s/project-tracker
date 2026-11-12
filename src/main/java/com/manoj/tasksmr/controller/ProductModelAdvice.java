package com.manoj.tasksmr.controller;

import com.manoj.tasksmr.enums.Product;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Makes the full product list available to every view as {@code productList}, so JSPs and
 * JavaScript can build product pills and dropdowns from it instead of naming products.
 */
@ControllerAdvice
public class ProductModelAdvice {

    @ModelAttribute("productList")
    public Product[] productList() {
        return Product.values();
    }
}
