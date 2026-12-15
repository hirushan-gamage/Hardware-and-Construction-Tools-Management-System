package com.example.Hardware_and_Construction_Tools_Management_System;

import com.hardwaremanagement.HardwareManagementApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = HardwareManagementApplication.class)
@AutoConfigureMockMvc
class CatalogControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void catalogLoadsPublicProductsWithPricesAndImages() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hardware &amp; Construction Catalog")))
                .andExpect(content().string(containsString("Copper Wire")))
                .andExpect(content().string(containsString("437.50")))
                .andExpect(content().string(containsString("/images/products/")))
                .andExpect(content().string(containsString("/images/product-placeholder.svg")))
                .andExpect(content().string(containsString("View Details")))
                .andExpect(content().string(not(containsString("BuildMart Supplies"))))
                .andExpect(content().string(not(containsString("1,800.00"))));
    }

    @Test
    void catalogSearchAndSortWorkDynamically() throws Exception {
        mockMvc.perform(get("/catalog").param("keyword", "Hammer"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Claw Hammer 16oz")))
                .andExpect(content().string(containsString("1,012.50")))
                .andExpect(content().string(not(containsString("Copper Wire"))));

        mockMvc.perform(get("/catalog").param("keyword", "NonExistentToolXYZ"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No Matching Products Found")));

        mockMvc.perform(get("/catalog").param("sort", "price_asc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PVC Pipe 1 inch")));
    }

    @Test
    void productDetailDisplaysPublicInfoAndHidesInternalData() throws Exception {
        mockMvc.perform(get("/catalog/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Copper Wire")))
                .andExpect(content().string(containsString("437.50")))
                .andExpect(content().string(containsString("IN STOCK")))
                .andExpect(content().string(not(containsString("Aisle A, Shelf 1"))))
                .andExpect(content().string(not(containsString("48 units available"))))
                .andExpect(content().string(not(containsString("350.00"))))
                .andExpect(content().string(not(containsString("BuildMart Supplies"))));

        mockMvc.perform(get("/catalog/CW001"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Copper Wire")));
    }

    @Test
    void missingProductShowsUserFriendlyError() throws Exception {
        mockMvc.perform(get("/catalog/999999"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Product Not Found")))
                .andExpect(content().string(containsString("Browse All Products")));
    }

    @Test
    void placeholderImageIsPubliclyAccessible() throws Exception {
        mockMvc.perform(get("/images/product-placeholder.svg"))
                .andExpect(status().isOk());
    }
}
