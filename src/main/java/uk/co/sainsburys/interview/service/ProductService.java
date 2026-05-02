package uk.co.sainsburys.interview.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.co.sainsburys.interview.client.ProductsClient;
import uk.co.sainsburys.interview.client.model.Product;
import uk.co.sainsburys.interview.client.model.ProductPrice;
import uk.co.sainsburys.interview.controller.response.UnifiedProduct;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class ProductService {


    @Autowired
    ProductsClient productClient;

    public List<UnifiedProduct> retrieveProductData(Optional<String> productType){
        List<UnifiedProduct> combined = null;
        try {
            Set<Product> productList=   productClient.getProducts();
            Set<ProductPrice> productPriceSet=productClient.getProductsPrices();
            Map<Integer, ProductPrice> pricesById = productPriceSet.stream()
                    .collect(Collectors.toMap(ProductPrice::productUid, p -> p));
            combined = productList.stream()
                    .filter(d -> pricesById.containsKey(d.productUid()))
                    .map(d -> {
                        ProductPrice p = pricesById.get(d.productUid());
                        return new UnifiedProduct(d.productUid(), d.productType(), d.name(), d.fullUrl(), p.unitPrice(),
                                p.unitPriceMeasure(),p.unitPriceMeasureAmount());
                    })
                    .collect(Collectors.toList());

            if (productType.isPresent()) {
                combined = combined.stream()
                        .filter(d -> d.productType().equalsIgnoreCase(productType.get()))
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        return combined;


    }

}
