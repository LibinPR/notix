package com.notix.product.controller;

import com.notix.product.entity.Product;
import com.notix.product.service.ProductService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @PostMapping
  public Product createProduct(@RequestParam String name, @RequestParam Integer stockQuantity) {
    return productService.createProduct(name, stockQuantity);
  }

  @GetMapping
  public List<Product> getAllProducts() {
    return productService.getAllProducts();
  }

  @PostMapping("/{id}/reserve")
  public Product reserveStock(
                @PathVariable Long id, 
                @RequestParam Integer quantity) {
    return productService.reserveStock(id, quantity);
  }

  @GetMapping("/{id}")
  public Product getProduct(@PathVariable Long id) {
    return productService.getProductById(id);
  }

  @PutMapping("/{id}")
  public Product updateProduct(
              @PathVariable Long id,
              @RequestParam String name
  ) {
      return productService.updateProduct(
                                  id,
                                  name
      );
  }
}