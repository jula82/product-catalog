package pl.jula.productcatalog;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductCatalogApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldReturnProductsEndpoint() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCreateProductAndRetrieveItFromDatabase() throws Exception {
        // 1. Create category
        String categoryResponse = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Integration Test Electronics"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode categoryJson = objectMapper.readTree(categoryResponse);
        String categoryId = categoryJson.get("id").asText();

        // 2. Create attribute
        String attributeResponse = mockMvc.perform(post("/api/attributes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "INTEGRATION_BRAND",
                                  "name": "Integration Brand",
                                  "type": "TEXT",
                                  "required": true,
                                  "multiValue": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode attributeJson = objectMapper.readTree(attributeResponse);
        String attributeId = attributeJson.get("id").asText();

        // 3. Assign attribute to category
        mockMvc.perform(post("/api/categories/{id}/attributes", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "attributeId": "%s"
                                }
                                """.formatted(attributeId)))
                .andExpect(status().isOk());

        // 4. Create product
        String ean = generateUniqueEan();

        String productResponse = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ean": "%s",
                                  "name": "Integration Test Product",
                                  "categoryId": "%s",
                                  "attributeValues": [
                                    {
                                      "attributeId": "%s",
                                      "position": 0,
                                      "textValue": "Samsung"
                                    }
                                  ]
                                }
                                """.formatted(ean, categoryId, attributeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ean").value(ean))
                .andExpect(jsonPath("$.name").value("Integration Test Product"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode productJson = objectMapper.readTree(productResponse);
        String productId = productJson.get("id").asText();

        // 5. Retrieve product from database through API
        mockMvc.perform(get("/api/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.ean").value(ean))
                .andExpect(jsonPath("$.name").value("Integration Test Product"))
                .andExpect(jsonPath("$.categoryId").value(categoryId))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.attributeValues[0].textValue").value("Samsung"));
    }

    private String generateUniqueEan() {
        String base = String.format(
                "%012d",
                Math.floorMod(System.nanoTime(), 1_000_000_000_000L)
        );

        int sum = 0;

        for (int i = 0; i < base.length(); i++) {
            int digit = Character.getNumericValue(base.charAt(i));
            sum += digit * (i % 2 == 0 ? 1 : 3);
        }

        int checkDigit = (10 - sum % 10) % 10;

        return base + checkDigit;
    }


    @Test
    void shouldRejectProductWithInvalidEan() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ean": "123",
                                  "name": "Invalid Product",
                                  "categoryId": "00000000-0000-0000-0000-000000000001",
                                  "attributeValues": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
	void shouldRejectProductWithNonExistingCategory() throws Exception {
		String ean = generateUniqueEan();

		mockMvc.perform(post("/api/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								"ean": "%s",
								"name": "Invalid Category Product",
								"categoryId": "00000000-0000-0000-0000-000000000001",
								"attributeValues": []
								}
								""".formatted(ean)))
				.andExpect(status().isNotFound());
	}


    @Test
    void shouldRejectProductWithAttributeNotAssignedToCategory() throws Exception {
        // Create category without attributes
        String categoryResponse = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Category Without Attributes"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String categoryId = objectMapper.readTree(categoryResponse)
                .get("id").asText();

        // Create attribute, but do not assign it to the category
        String attributeResponse = mockMvc.perform(post("/api/attributes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "UNASSIGNED_ATTRIBUTE",
                                  "name": "Unassigned Attribute",
                                  "type": "TEXT",
                                  "required": false,
                                  "multiValue": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String attributeId = objectMapper.readTree(attributeResponse)
                .get("id").asText();

        // Try to create product using an attribute not assigned to its category
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ean": "%s",
                                  "name": "Product With Invalid Attribute",
                                  "categoryId": "%s",
                                  "attributeValues": [
                                    {
                                      "attributeId": "%s",
                                      "position": 0,
                                      "textValue": "Invalid"
                                    }
                                  ]
                                }
                                """.formatted(
                                generateUniqueEan(),
                                categoryId,
                                attributeId
                        )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectActivationWhenRequiredAttributeIsMissing() throws Exception {
        // Create category
        String categoryResponse = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Required Attribute Category"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String categoryId = objectMapper.readTree(categoryResponse)
                .get("id").asText();

        // Create required attribute
        String attributeResponse = mockMvc.perform(post("/api/attributes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "REQUIRED_BRAND",
                                  "name": "Required Brand",
                                  "type": "TEXT",
                                  "required": true,
                                  "multiValue": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String attributeId = objectMapper.readTree(attributeResponse)
                .get("id").asText();

        // Assign required attribute to category
        mockMvc.perform(post("/api/categories/{id}/attributes", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "attributeId": "%s"
                                }
                                """.formatted(attributeId)))
                .andExpect(status().isOk());

        // Create product without attribute value
        String productResponse = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ean": "%s",
                                  "name": "Incomplete Product",
                                  "categoryId": "%s",
                                  "attributeValues": []
                                }
                                """.formatted(generateUniqueEan(), categoryId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String productId = objectMapper.readTree(productResponse)
                .get("id").asText();

        // Activation must fail because the required attribute is missing
        mockMvc.perform(post("/api/products/{id}/activate", productId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());
    }

}
