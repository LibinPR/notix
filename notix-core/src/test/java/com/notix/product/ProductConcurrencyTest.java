package com.notix.product;

import com.notix.product.entity.Product;
import com.notix.product.repository.ProductRepository;
import com.notix.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.concurrent.CountDownLatch;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SpringBootTest
public class ProductConcurrencyTest {

  private Long productId;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setup() {

        // productRepository.deleteAll();

        Product product = new Product("Iphone", 5);
        Product savedProduct = productRepository.save(product);

       productId = savedProduct.getId();
    }

    @Test
    void concurrentStockReservationTest() throws Exception {

        ExecutorService executorService =
                Executors.newFixedThreadPool(10);

        CountDownLatch latch = new CountDownLatch(10);

        for (int i = 0; i < 10; i++) {

            executorService.submit(() -> {

                try {
                    productService.reserveStock(productId, 1);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                } finally {
                    latch.countDown();
                }

            });
        }

        latch.await();

        Product product =
                productRepository.findById(productId).orElseThrow();

        System.out.println(
                "Final stock: " + product.getStockQuantity()
        );
    }
}