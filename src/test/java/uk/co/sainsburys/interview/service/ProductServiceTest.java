package uk.co.sainsburys.interview.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.co.sainsburys.interview.client.ProductsClient;
import uk.co.sainsburys.interview.client.model.Product;
import uk.co.sainsburys.interview.client.model.ProductPrice;
import uk.co.sainsburys.interview.controller.response.UnifiedProduct;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductsClient productClient;

    @InjectMocks
    private ProductService productService;

    private Set<Product> products;
    private Set<ProductPrice> prices;


    @BeforeEach
    void setUp(){
        products = Set.of(
                new Product(111, "DEMO",   "Widget", "https://sainsburys.co.uk/widget"),
                new Product(222, "PREMIUM", "Gadget", "https://sainsburys.co.uk/gadget"),
                new Product(333, "DEMO",   "Donut",  "https://sainsburys.co.uk/donut")
        );
        prices = Set.of(
                new ProductPrice(111, 1.99, "kg",   1),
                new ProductPrice(222, 5.49, "g",    100),
                new ProductPrice(333, 0.75, "each", 1)
        );
    }


    @Test
    void retriveProductDataNoFilterReturnsAllMerged() {
        when(productClient.getProducts()).thenReturn(products);
        when(productClient.getProductsPrices()).thenReturn(prices);

        List<UnifiedProduct> result = productService.retrieveProductData(Optional.empty());

        assertThat(result).hasSize(3);
        assertThat(result).extracting(UnifiedProduct::productUid)
                .containsExactlyInAnyOrder(111, 222, 333);
    }

    @Test
    void retrieveProductData_mergesFieldsCorrectly() {
        when(productClient.getProducts()).thenReturn(Set.of(
                new Product(111, "DEMO", "Widget", "https://sainsburys.co.uk/widget")
        ));
        when(productClient.getProductsPrices()).thenReturn(Set.of(
                new ProductPrice(111, 1.99, "kg", 1)
        ));

        List<UnifiedProduct> result = productService.retrieveProductData(Optional.empty());

        assertThat(result).hasSize(1);
        UnifiedProduct p = result.get(0);
        assertThat(p.productUid()).isEqualTo(111);
        assertThat(p.productType()).isEqualTo("DEMO");
        assertThat(p.name()).isEqualTo("Widget");
        assertThat(p.fullUrl()).isEqualTo("https://sainsburys.co.uk/widget");
        assertThat(p.unitPrice()).isEqualTo(1.99);
        assertThat(p.unitPriceMeasure()).isEqualTo("kg");
        assertThat(p.unitPriceMeasureAmount()).isEqualTo(1);
    }

    @Test
    void retrieveProductData_filterByType_returnsOnlyMatching() {
        when(productClient.getProducts()).thenReturn(products);
        when(productClient.getProductsPrices()).thenReturn(prices);

        List<UnifiedProduct> result = productService.retrieveProductData(Optional.of("DEMO"));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(UnifiedProduct::productType)
                .containsOnly("DEMO");
    }

    @Test
    void retrieveProductData_filterByUnknownType_returnsEmpty() {
        when(productClient.getProducts()).thenReturn(products);
        when(productClient.getProductsPrices()).thenReturn(prices);

        List<UnifiedProduct> result = productService.retrieveProductData(Optional.of("UNKNOWN"));

        assertThat(result).isEmpty();
    }

    @Test
    void retrieveProductData_typeFilterIsCaseInsensitive() {
        when(productClient.getProducts()).thenReturn(products);
        when(productClient.getProductsPrices()).thenReturn(prices);

        List<UnifiedProduct> result = productService.retrieveProductData(Optional.of("DEMO"));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(UnifiedProduct::productType)
                .containsOnly("DEMO");
    }

    @Test
    void retrieveProductData_productWithNoMatchingPrice_isExcluded() {
        when(productClient.getProducts()).thenReturn(products);
        when(productClient.getProductsPrices()).thenReturn(Set.of(
                new ProductPrice(111, 1.99, "kg", 1)  // only one price
        ));

        List<UnifiedProduct> result = productService.retrieveProductData(Optional.empty());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).productUid()).isEqualTo(111);
    }

    @Test
    void retrieveProductData_clientThrowsException_throwsRuntimeException() {
        when(productClient.getProducts()).thenThrow(new RuntimeException("API down"));

        assertThatThrownBy(() ->
                productService.retrieveProductData(Optional.empty()))
                .isInstanceOf(RuntimeException.class);
    }
}