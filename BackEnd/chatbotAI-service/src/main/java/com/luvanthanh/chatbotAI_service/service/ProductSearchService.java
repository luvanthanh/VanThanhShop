package com.luvanthanh.chatbotAI_service.service;

import com.luvanthanh.chatbotAI_service.client.ProductCatalogClient;
import com.luvanthanh.chatbotAI_service.dto.ProductCatalogResponse;
import com.luvanthanh.chatbotAI_service.dto.ProductDto;
import com.luvanthanh.chatbotAI_service.dto.ProductSearchRequest;
import com.luvanthanh.chatbotAI_service.dto.ProductVariantDto;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ProductSearchService {
    private static final Pattern MAX_PRICE = Pattern.compile(
            "(?:(?:duoi|toi da|khong qua|ngan sach|budget|tam|khoang)\\s*)?(\\d+(?:[.,]\\d+)?)\\s*(trieu|tr|million|m)");
    private static final Pattern RAM = Pattern.compile("(?:(\\d+)\\s*gb\\s*ram|ram\\s*(\\d+))");
    private static final Pattern ROM = Pattern.compile("(?:(?:rom|bo nho|luu tru)\\s*(\\d+)\\s*(tb|gb)?|(\\d+)\\s*(tb|gb)\\s*(?:rom|bo nho))");
    private static final Pattern SCREEN = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*(?:inch|inches|in\\b)");
    private static final Set<String> STOP_WORDS = Set.of(
            "toi", "minh", "ban", "cho", "tim", "mua", "can", "muon", "co", "nao", "loai", "may",
            "dien", "thoai", "san", "pham", "gia", "tot", "phu", "hop", "voi", "va", "la", "mot",
            "duoi", "da", "tam", "khoang", "trieu", "tr", "ngan", "sach", "ram", "rom", "gb", "tb",
            "inch", "inches", "man", "hinh", "mau", "sac", "bo", "nho", "luu", "tru", "con", "hang",
            "xin", "chao", "ad", "oi", "a", "giup", "den", "black", "trang", "white", "bac",
            "silver", "xam", "gray", "xanh", "blue", "purple", "hong", "pink", "cam", "orange",
            "vang", "gold");
    private static final List<String> BRANDS = List.of(
            "samsung", "xiaomi", "oppo", "vivo", "realme", "honor", "nothing", "nubia", "motorola", "apple", "iphone");

    private final ProductCatalogClient productCatalogClient;

    public ProductSearchService(ProductCatalogClient productCatalogClient) {
        this.productCatalogClient = productCatalogClient;
    }

    public SearchResult search(String message) {
        Criteria criteria = Criteria.from(message);
        boolean hasSearchIntent = criteria.hasFilters() || !criteria.keywords().isEmpty()
                || normalize(message).matches(".*\\b(dien thoai|smartphone|san pham|tu van|goi y|chon may)\\b.*");
        if (!hasSearchIntent) return new SearchResult(List.of(), false);

        ProductSearchRequest request = new ProductSearchRequest(criteria.keyword(), criteria.brand(),
                criteria.maxPrice(), criteria.minRam(), criteria.minRom(), criteria.minScreen(),
                criteria.maxScreen(), criteria.color(), true);
        ProductCatalogResponse response = productCatalogClient.searchProducts(request);
        List<ProductDto> matches = response == null || response.data() == null ? List.of() : response.data();

        List<ScoredProduct> scored = new ArrayList<>();
        for (ProductDto product : matches) {
            if (product == null || product.productId() == null) continue;
            List<ProductVariantDto> matchingVariants = safeVariants(product).stream()
                    .filter(criteria::matches)
                    .toList();
            if (matchingVariants.isEmpty()) continue;

            String productText = normalize(String.join(" ", safe(product.productName()), safe(product.productBrand()),
                    safe(product.productDescription())));
            int score = (int) criteria.keywords().stream().filter(productText::contains).count();
            ProductDto filtered = new ProductDto(product.productId(), product.productBrand(), product.productName(),
                    product.productScreenSize(), product.productDescription(), product.productImageThumbnail(),
                    matchingVariants.stream().limit(6).toList());
            scored.add(new ScoredProduct(filtered, score, lowestPrice(matchingVariants)));
        }

        scored.sort(Comparator.comparingInt(ScoredProduct::keywordScore).reversed()
                .thenComparingDouble(ScoredProduct::lowestPrice));
        return new SearchResult(scored.stream().limit(8).map(ScoredProduct::product).toList(), true);
    }

    private static List<ProductVariantDto> safeVariants(ProductDto product) {
        return product.productVariantResponses() == null ? List.of() : product.productVariantResponses().stream()
                .filter(variant -> variant != null && variant.productPrice() != null
                        && (variant.productStockQuantity() == null || variant.productStockQuantity() > 0))
                .toList();
    }

    private static double lowestPrice(List<ProductVariantDto> variants) {
        return variants.stream().mapToDouble(ProductVariantDto::productPrice).min().orElse(Double.MAX_VALUE);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String normalize(String value) {
        String decomposed = Normalizer.normalize(safe(value).toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "").replace('\u0111', 'd')
                .replaceAll("[^a-z0-9.]+", " ").trim();
    }

    private record ScoredProduct(ProductDto product, int keywordScore, double lowestPrice) { }

    public record SearchResult(List<ProductDto> products, boolean hasSearchIntent) { }

    private record Criteria(String keyword, String brand, String color, Double maxPrice, Integer minRam,
                            Integer minRom, Float minScreen, Float maxScreen, List<String> keywords) {
        private static Criteria from(String message) {
            String normalized = normalize(message);
            Double maxPrice = parseMaxPrice(normalized);
            Integer minRam = parseInt(RAM, normalized);
            Integer minRom = parseRom(normalized);
            Float minScreen = parseScreen(normalized);
            String brand = detectBrand(normalized);
            String color = detectColor(normalized);
            List<String> keywords = List.of(normalized.split("\\s+")).stream()
                    .filter(token -> token.length() > 1 && !STOP_WORDS.contains(token)
                            && !BRANDS.contains(token) && !token.matches("\\d+(?:\\.\\d+)?(?:gb|tb)?"))
                    .distinct().toList();
            String keyword = keywords.isEmpty() ? null : String.join(" ", keywords);
            return new Criteria(keyword, brand, color, maxPrice, minRam, minRom, minScreen, null, keywords);
        }

        private boolean hasFilters() {
            return brand != null || color != null || maxPrice != null || minRam != null || minRom != null || minScreen != null;
        }

        private boolean matches(ProductVariantDto variant) {
            return (maxPrice == null || variant.productPrice() <= maxPrice)
                    && (minRam == null || (variant.productRam() != null && variant.productRam() >= minRam))
                    && (minRom == null || (variant.productRom() != null && variant.productRom() >= minRom))
                    && (color == null || (variant.productColor() != null
                    && normalize(variant.productColor()).contains(color)));
        }

        private static String detectBrand(String normalized) {
            if (normalized.contains("iphone") || normalized.contains("apple")) return "iphone";
            return BRANDS.stream().filter(normalized::contains).findFirst().orElse(null);
        }

        private static String detectColor(String normalized) {
            if (normalized.contains("den") || normalized.contains("black")) return "black";
            if (normalized.contains("trang") || normalized.contains("white")) return "white";
            if (normalized.contains("bac") || normalized.contains("silver")) return "silver";
            if (normalized.contains("xam") || normalized.contains("gray")) return "gray";
            if (normalized.contains("xanh") || normalized.contains("blue")) return "blue";
            if (normalized.contains("tim") || normalized.contains("purple")) return "purple";
            if (normalized.contains("hong") || normalized.contains("pink")) return "pink";
            if (normalized.contains("cam") || normalized.contains("orange")) return "orange";
            if (normalized.contains("vang") || normalized.contains("gold")) return "gold";
            return null;
        }

        private static Double parseMaxPrice(String normalized) {
            Matcher matcher = MAX_PRICE.matcher(normalized);
            if (!matcher.find()) return null;
            double amount = Double.parseDouble(matcher.group(1).replace(',', '.'));
            return amount * 1_000_000;
        }

        private static Integer parseInt(Pattern pattern, String value) {
            Matcher matcher = pattern.matcher(value);
            if (!matcher.find()) return null;
            return Integer.parseInt(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
        }

        private static Integer parseRom(String normalized) {
            Matcher matcher = ROM.matcher(normalized);
            if (!matcher.find()) return null;
            String number = matcher.group(1) != null ? matcher.group(1) : matcher.group(3);
            String unit = matcher.group(2) != null ? matcher.group(2) : matcher.group(4);
            int value = Integer.parseInt(number);
            return "tb".equals(unit) ? value * 1024 : value;
        }

        private static Float parseScreen(String normalized) {
            Matcher matcher = SCREEN.matcher(normalized);
            return matcher.find() ? Float.parseFloat(matcher.group(1)) : null;
        }
    }
}
