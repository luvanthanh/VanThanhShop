package Myproject.product_service.Repository;

import Myproject.product_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

public interface ProductRepository extends JpaRepository<Product,Integer>
{
   Optional<Product> findById(int id);
   List<Product> findByProductBrand(String productBrand);
    List<Product> findByProductScreenSizeBetween(float min, float max);
    @Query("""
    SELECT DISTINCT p
    FROM Product p
    JOIN p.variants v
    WHERE v.productPrice BETWEEN :minPrice AND :maxPrice
    """)
    List<Product> findByProductPriceBetween(Double minPrice, Double maxPrice);
    List<Product> findByProductNameContainingIgnoreCase(String name);

    @Query("""
            SELECT DISTINCT p
            FROM Product p
            WHERE (:keyword IS NULL
                    OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(p.productDescription, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:brand IS NULL
                    OR LOWER(p.productBrand) LIKE LOWER(CONCAT('%', :brand, '%'))
                    OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :brand, '%')))
              AND (:minScreen IS NULL OR p.productScreenSize >= :minScreen)
              AND (:maxScreen IS NULL OR p.productScreenSize <= :maxScreen)
              AND EXISTS (
                    SELECT v.productVariantId
                    FROM ProductVariant v
                    WHERE v.product = p
                      AND (:maxPrice IS NULL OR v.productPrice <= :maxPrice)
                      AND (:minRam IS NULL OR v.productRam >= :minRam)
                      AND (:minRom IS NULL OR v.productRom >= :minRom)
                      AND (:color IS NULL
                            OR LOWER(v.productColor) LIKE LOWER(CONCAT('%', :color, '%')))
                      AND (:inStockOnly IS NULL OR :inStockOnly = false
                            OR v.productStockQuantity > 0)
              )
            ORDER BY p.productId
            """)
    List<Product> searchProducts(@Param("keyword") String keyword,
                                 @Param("brand") String brand,
                                 @Param("maxPrice") java.math.BigDecimal maxPrice,
                                 @Param("minRam") Integer minRam,
                                 @Param("minRom") Integer minRom,
                                 @Param("minScreen") Float minScreen,
                                 @Param("maxScreen") Float maxScreen,
                                 @Param("color") String color,
                                 @Param("inStockOnly") Boolean inStockOnly);

    @Query("""
            SELECT DISTINCT p
            FROM Product p
            JOIN p.variants v
            WHERE v.productRam = :ram
            """)
    List<Product> findByProductRam(@Param("ram") int ram);

    @Query("""
        SELECT DISTINCT p
        FROM Product p
        JOIN p.variants v
        WHERE v.productRom = :rom
        """)
    List<Product> findByProductRom(@Param("rom") int rom);

    @Query("""
        SELECT DISTINCT p
        FROM Product p
        JOIN p.variants v
        WHERE v.productColor = :color
        """)
    List<Product> findByProductColor(@Param("color") String color);


    @Query("""
    SELECT p
    FROM Product p
    JOIN p.variants v
    GROUP BY p
    ORDER BY MIN(v.productPrice) ASC
    """)
    List<Product> sortByLowestPriceAsc();

    @Query("""
    SELECT p
    FROM Product p
    JOIN p.variants v
    GROUP BY p
    ORDER BY MIN(v.productPrice) DESC
""")
    List<Product> sortByLowestPriceDesc();

}
