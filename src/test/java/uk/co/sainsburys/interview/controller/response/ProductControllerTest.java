package uk.co.sainsburys.interview.controller.response;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.co.sainsburys.interview.service.ProductService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

  /*  @Autowired
    private ObjectMapper objectMapper;*/

    @MockBean
    private ProductService productService;

    private UnifiedProduct sampleProduct(int uid, String product_type) {
        return new UnifiedProduct(uid, product_type, "Product " + uid,
                "https://sainsburys.co.uk/" + uid, 1.99, "kg", 1);
    }

    @Test
    void getProducts_returns200WithAllProducts() throws Exception {
        List<UnifiedProduct> products = List.of(
                sampleProduct(111, "BASIC"),
                sampleProduct(222, "PREMIUM")
        );
        when(productService.retrieveProductData(Optional.empty())).thenReturn(products);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].product_uid").value("111"))
                .andExpect(jsonPath("$[0].product_type").value("BASIC"))
                .andExpect(jsonPath("$[0].full_url").value("https://sainsburys.co.uk/111"))
                .andExpect(jsonPath("$[0].unit_price").value(1.99))
                .andExpect(jsonPath("$[0].unit_price_measure").value("kg"))
                .andExpect(jsonPath("$[0].unit_price_measure_amount").value(1));
    }

    @Test
    void getProducts_withproduct_typeFilter_returns200FilteredProducts() throws Exception {
        List<UnifiedProduct> filtered = List.of(sampleProduct(111, "BASIC"));
        when(productService.retrieveProductData(Optional.of("BASIC"))).thenReturn(filtered);

        mockMvc.perform(get("/products").param("type", "BASIC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].product_type").value("BASIC"));
    }

    @Test
    void getProducts_withUnknownproduct_type_returns200EmptyArray() throws Exception {
        when(productService.retrieveProductData(Optional.of("UNKNOWN"))).thenReturn(List.of());

        mockMvc.perform(get("/products").param("product_type", "UNKNOWN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getProducts_returnsCorrectJsonFieldNames() throws Exception {
        when(productService.retrieveProductData(Optional.empty()))
                .thenReturn(List.of(sampleProduct(333, "BASIC")));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].product_uid").exists())
                .andExpect(jsonPath("$[0].product_type").exists())
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].full_url").exists())
                .andExpect(jsonPath("$[0].unit_price").exists())
                .andExpect(jsonPath("$[0].unit_price_measure").exists())
                .andExpect(jsonPath("$[0].unit_price_measure_amount").exists());
    }
}