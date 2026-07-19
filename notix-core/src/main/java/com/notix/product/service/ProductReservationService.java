package com.notix.product.service;

import com.notix.product.entity.Product;
import com.notix.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductReservationService {

  private final ProductRepository productRepository;

  public ProductReservationService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  @Transactional
  public Product reserveStockTransactional(Long productId , Integer quantity) {

        Product product = productRepository.findById(productId)
          .orElseThrow(() -> new RuntimeException("Product not found"));

    if(product.getStockQuantity() < quantity) {
      throw new RuntimeException("Insufficient stock");
    }

    product.setStockQuantity(
      product.getStockQuantity() - quantity
    );

    return productRepository.save(product);
  }
}