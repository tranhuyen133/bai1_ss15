package re.bai1_ss15.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /*
     * PHẦN 1 - PHÂN TÍCH LOGIC
     *
     * Code cũ:
     * List<Product> findByCategoryAndPriceLessThan(String category, Double maxPrice);
     *
     * Có 2 lỗi logic so với yêu cầu nghiệp vụ:
     *
     * 1. Sai ở điều kiện giá:
     *    - Nghiệp vụ yêu cầu: giá bán nhỏ hơn hoặc bằng mức giá khách hàng nhập.
     *    - Nghĩa là phải lấy các sản phẩm có price <= maxPrice.
     *    - Nhưng code cũ dùng PriceLessThan, tương đương với price < maxPrice.
     *    - Do đó, sản phẩm có giá đúng bằng maxPrice sẽ bị loại sai.
     *
     *    Ví dụ:
     *    Người dùng lọc:
     *      category = "Điện thoại"
     *      maxPrice = 10000000
     *
     *    Dữ liệu:
     *      Product A: category = "Điện thoại", price = 10000000, stockQuantity = 5
     *
     *    Theo nghiệp vụ:
     *      Product A phải được hiển thị vì 10000000 <= 10000000 và còn hàng.
     *
     *    Nhưng code cũ:
     *      findByCategoryAndPriceLessThan(...)
     *      chỉ lấy price < 10000000
     *
     *    Kết quả:
     *      Product A không xuất hiện.
     *      Đây là sai logic.
     *
     *
     * 2. Thiếu điều kiện còn hàng trong kho:
     *    - Nghiệp vụ yêu cầu bắt buộc sản phẩm phải còn hàng.
     *    - Nghĩa là stockQuantity > 0.
     *    - Nhưng code cũ chỉ lọc theo category và price, không lọc stockQuantity.
     *    - Do đó, sản phẩm đã hết hàng vẫn có thể xuất hiện.
     *
     *    Ví dụ:
     *    Người dùng lọc:
     *      category = "Điện thoại"
     *      maxPrice = 10000000
     *
     *    Dữ liệu:
     *      Product B: category = "Điện thoại", price = 9000000, stockQuantity = 0
     *
     *    Theo nghiệp vụ:
     *      Product B không được hiển thị vì đã hết hàng.
     *
     *    Nhưng code cũ:
     *      findByCategoryAndPriceLessThan(...)
     *      vẫn lấy Product B vì:
     *        category đúng
     *        price < 10000000
     *
     *    Kết quả:
     *      Product B vẫn xuất hiện.
     *      Đây là sai logic.
     *
     *
     * PHẦN 2 - TÊN HÀM ĐÚNG
     *
     * Quy tắc nghiệp vụ đầy đủ:
     *   - category phải đúng danh mục được chọn
     *   - price phải nhỏ hơn hoặc bằng maxPrice
     *   - stockQuantity phải lớn hơn 0
     *
     * Trong Spring Data JPA Derived Query:
     *   - LessThanEqual dùng cho <=
     *   - GreaterThan dùng cho >
     *
     * Vì vậy tên hàm đúng là:
     */

    List<Product> findByCategoryAndPriceLessThanEqualAndStockQuantityGreaterThan(
            String category,
            Double maxPrice,
            Integer stockQuantity
    );
}