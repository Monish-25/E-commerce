package com.srisaravana.marketing.config;

import com.srisaravana.marketing.model.Brand;
import com.srisaravana.marketing.model.Category;
import com.srisaravana.marketing.model.CategoryType;
import com.srisaravana.marketing.model.Product;
import com.srisaravana.marketing.model.Role;
import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.repository.BrandRepository;
import com.srisaravana.marketing.repository.CategoryRepository;
import com.srisaravana.marketing.repository.ProductRepository;
import com.srisaravana.marketing.repository.UserRepository;
import java.math.BigDecimal;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository,
                               BrandRepository brandRepository,
                               CategoryRepository categoryRepository,
                               ProductRepository productRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByEmail("admin@srisaravana.com").isEmpty()) {
                User admin = new User();
                admin.setFullName("Sri Saravana Admin");
                admin.setEmail("admin@srisaravana.com");
                admin.setPhoneNumber("9999999999");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setDealerApproved(true);
                admin.setRoles(Set.of(Role.ADMIN, Role.CUSTOMER));
                userRepository.save(admin);
            }

            Brand pigeon = brandRepository.findByNameIgnoreCase("Pigeon")
                    .orElseGet(() -> brandRepository.save(new Brand("Pigeon")));
            Brand ruchi = brandRepository.findByNameIgnoreCase("Ruchi")
                    .orElseGet(() -> brandRepository.save(new Brand("Ruchi")));
            Brand pencil = brandRepository.findByNameIgnoreCase("Pencil")
                    .orElseGet(() -> brandRepository.save(new Brand("Pencil")));

            Category utensils = categoryRepository.findByNameIgnoreCase("Utensils")
                    .orElseGet(() -> categoryRepository.save(new Category("Utensils", CategoryType.UTENSILS)));
            Category plastic = categoryRepository.findByNameIgnoreCase("Plastic Items")
                    .orElseGet(() -> categoryRepository.save(new Category("Plastic Items", CategoryType.PLASTIC)));
            Category electronics = categoryRepository.findByNameIgnoreCase("Electronics")
                    .orElseGet(() -> categoryRepository.save(new Category("Electronics", CategoryType.ELECTRONICS)));

            if (productRepository.count() == 0) {
                Product cooker = new Product();
                cooker.setName("Pigeon Pressure Cooker");
                cooker.setDescription("Durable pressure cooker ideal for kitchen and utensil shops.");
                cooker.setDealerPrice(new BigDecimal("1450.00"));
                cooker.setRetailPrice(new BigDecimal("1799.00"));
                cooker.setStockQuantity(40);
                cooker.setImageUrl("https://images.unsplash.com/photo-1584990347449-a2d4d9dba4f6?auto=format&fit=crop&w=900&q=80");
                cooker.setBrand(pigeon);
                cooker.setCategory(utensils);
                productRepository.save(cooker);

                Product soapBox = new Product();
                soapBox.setName("Ruchi Plastic Soap Box");
                soapBox.setDescription("Strong plastic soap box for everyday household use.");
                soapBox.setDealerPrice(new BigDecimal("28.00"));
                soapBox.setRetailPrice(new BigDecimal("45.00"));
                soapBox.setStockQuantity(300);
                soapBox.setImageUrl("https://images.unsplash.com/photo-1616627981459-a19c61c6840f?auto=format&fit=crop&w=900&q=80");
                soapBox.setBrand(ruchi);
                soapBox.setCategory(plastic);
                productRepository.save(soapBox);

                Product bottle = new Product();
                bottle.setName("Pencil Water Bottle");
                bottle.setDescription("Leak-proof bottle suitable for retail customers and wholesale shop orders.");
                bottle.setDealerPrice(new BigDecimal("85.00"));
                bottle.setRetailPrice(new BigDecimal("125.00"));
                bottle.setStockQuantity(180);
                bottle.setImageUrl("https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=900&q=80");
                bottle.setBrand(pencil);
                bottle.setCategory(plastic);
                productRepository.save(bottle);
            }
        };
    }
}
