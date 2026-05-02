package uk.co.sainsburys.interview.controller.response;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.co.sainsburys.interview.client.model.Product;
import uk.co.sainsburys.interview.service.ProductService;

import java.util.List;
import java.util.Optional;


@RestController
public class ProductController {


    @Autowired
    ProductService productService;

    @RequestMapping(value   = "/products", method  = RequestMethod.GET)
    public  ResponseEntity<List<UnifiedProduct>> retrieveProducts(@RequestParam(value = "product_type", required = false)  String productType){
      return  ResponseEntity.ok( productService.retrieveProductData(Optional.ofNullable(productType)));
    }
}
