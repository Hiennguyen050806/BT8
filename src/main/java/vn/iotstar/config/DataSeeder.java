package vn.iotstar.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.util.Date;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(CategoryRepository categoryRepo, ProductRepository productRepo) {
        return args -> {
            if (categoryRepo.count() > 0) {
                return;
            }

            Category laptop = categoryRepo.save(new Category(null, "Laptop", "fa-solid fa-laptop"));
            Category phone = categoryRepo.save(new Category(null, "Điện thoại", "fa-solid fa-mobile-screen-button"));
            Category tablet = categoryRepo.save(new Category(null, "Máy tính bảng", "fa-solid fa-tablet-screen-button"));
            Category accessory = categoryRepo.save(new Category(null, "Phụ kiện", "fa-solid fa-headphones"));
            Category appliance = categoryRepo.save(new Category(null, "Gia dụng thông minh", "fa-solid fa-house-signal"));
            Category watch = categoryRepo.save(new Category(null, "Đồng hồ thông minh", "fa-solid fa-clock"));

            Date now = new Date();
            List<Product> products = List.of(
                    new Product("Chuột không dây Logitech M331", 50, 350000,
                            "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400",
                            "Chuột không dây chống ồn, kết nối ổn định 2.4GHz", 5.0, now, (short) 1, accessory),
                    new Product("Tai nghe Sony WH-CH520", 35, 1190000,
                            "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400",
                            "Tai nghe Bluetooth pin 50 giờ, âm thanh sống động", 10.0, now, (short) 1, accessory),
                    new Product("Bàn phím cơ Keychron K2", 20, 1950000,
                            "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400",
                            "Bàn phím cơ layout 75%, hỗ trợ Mac & Windows", 8.0, now, (short) 1, accessory),
                    new Product("Xiaomi Smart Band 9", 60, 890000,
                            "https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=400",
                            "Vòng đeo tay theo dõi sức khỏe, màn hình AMOLED", 0.0, now, (short) 1, watch),
                    new Product("Apple Watch SE 2024", 18, 5990000,
                            "https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=400",
                            "Đồng hồ thông minh hỗ trợ đo nhịp tim, phát hiện va chạm", 5.0, now, (short) 1, watch),
                    new Product("Samsung Galaxy A55 5G", 25, 9490000,
                            "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=400",
                            "Màn hình Super AMOLED 120Hz, khung viền kim loại", 7.0, now, (short) 1, phone),
                    new Product("iPhone 15 128GB", 15, 19490000,
                            "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400",
                            "Chip A16 Bionic, cổng USB-C, camera chính 48MP", 5.0, now, (short) 1, phone),
                    new Product("iPad Air M2 11 inch", 12, 16490000,
                            "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400",
                            "Chip Apple M2 mạnh mẽ, hỗ trợ Apple Pencil Pro", 4.0, now, (short) 1, tablet),
                    new Product("Samsung Galaxy Tab S9 FE", 22, 9290000,
                            "https://images.unsplash.com/photo-1561154464-82e9adf32764?w=400",
                            "Kèm bút S-Pen, chống nước IP68, màn hình 90Hz", 6.0, now, (short) 1, tablet),
                    new Product("Laptop ASUS Vivobook 15", 14, 13990000,
                            "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400",
                            "Intel Core i5 Gen 13, RAM 16GB, SSD 512GB NVMe", 10.0, now, (short) 1, laptop),
                    new Product("MacBook Air M3 13 inch", 10, 26990000,
                            "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400",
                            "Siêu mỏng nhẹ, chip M3, thời lượng pin lên đến 18 giờ", 3.0, now, (short) 1, laptop),
                    new Product("Robot hút bụi Roborock Q7 Max", 8, 7490000,
                            "https://images.unsplash.com/photo-1558317374-067fb5f30001?w=400",
                            "Lực hút 4200Pa, điều hướng LiDAR thông minh", 12.0, now, (short) 1, appliance)
            );
            productRepo.saveAll(products);
        };
    }
}
