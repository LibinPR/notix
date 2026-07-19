package com.notix.product.service;

import com.notix.product.entity.Product;
import com.notix.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import com.notix.notification.entity.NotificationOutbox;
import com.notix.notification.repository.NotificationOutboxRepository;
import com.notix.notification.service.NotificationService;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;

@Service
public class ProductService {

  private final ProductReservationService productReservationService;
  private final ProductRepository productRepository;
  private final NotificationService notificationService;
  private final NotificationOutboxRepository notificationOutboxRepository;

  public ProductService(
    ProductReservationService productReservationService , 
    ProductRepository productRepository, 
    NotificationService notificationService , 
    NotificationOutboxRepository notificationOutboxRepository) {
      
    this.productReservationService = productReservationService;
    this.productRepository = productRepository;
    this.notificationService = notificationService;
    this.notificationOutboxRepository = notificationOutboxRepository;
  }

  public Product createProduct(String name, Integer stockQuantity) {
    Product product = new Product(name, stockQuantity);
    return productRepository.save(product);
  }

  public List<Product> getAllProducts() {
    return productRepository.findAll();
  }

  public Product reserveStock(Long productId , Integer quantity) {
    int attempts = 0;

    while(attempts < 3) {
      try{
        Product product = productReservationService.reserveStockTransactional(productId, quantity);

        String eventId = "ORDER_CREATED" + UUID.randomUUID();

        notificationOutboxRepository.save(new NotificationOutbox(eventId, product.getName(), "PENDING"));

        return product;
      } catch(ObjectOptimisticLockingFailureException e) {
        attempts++;
        System.out.println("Retrying optimistic conflict...");
      }
    }
    throw new RuntimeException("Failed to reverse stock after retries");
  }

  @Cacheable(
        value = "products",
        key = "#id"
  )
  public Product getProductById(Long id) {

    System.out.println("Fetching from PostgreSQL DB....");
    return productRepository
            .findById(id)
            .orElseThrow(
              () -> new RuntimeException(
                "Product not found with id: " + id
              )
            );
  }

  @CacheEvict(
        value = "products",
        key = "#id"
  )
  public Product updateProduct(
                    Long id,
                    String name
  ) {
      Product product = productRepository.findById(id)
            .orElseThrow(
              () -> new RuntimeException(
                "Product not found"
              )
            );

      product.setName(name);

      return productRepository.save(product);
  }
}