
package pl.jula.productcatalog.attribute.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pl.jula.productcatalog.attribute.api.mapper.AttributeApiMapper;
import pl.jula.productcatalog.attribute.application.AttributeService;
import pl.jula.productcatalog.attribute.domain.AttributeDefinition;
import pl.jula.productcatalog.attribute.domain.AttributeType;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AttributeController.class)
@Import(AttributeApiMapper.class)
class AttributeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttributeService attributeService;

    private UUID attributeId;
    private AttributeDefinition attribute;

    @BeforeEach
    void setUp() {
        attributeId = UUID.randomUUID();

        attribute = new AttributeDefinition(
                attributeId,
                "BRAND",
                "Brand",
                AttributeType.TEXT,
                true,
                false,
                null
        );
    }

    @Test
    void shouldCreateAttribute() throws Exception {
        when(attributeService.create(
                anyString(),
                anyString(),
                any(AttributeType.class),
                anyBoolean(),
                anyBoolean(),
                isNull()
        )).thenReturn(attribute);

        mockMvc.perform(post("/api/attributes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "BRAND",
                                  "name": "Brand",
                                  "type": "TEXT",
                                  "required": true,
                                  "multiValue": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(attributeId.toString()))
                .andExpect(jsonPath("$.code").value("BRAND"))
                .andExpect(jsonPath("$.name").value("Brand"))
                .andExpect(jsonPath("$.type").value("TEXT"))
                .andExpect(jsonPath("$.required").value(true))
                .andExpect(jsonPath("$.multiValue").value(false));

        verify(attributeService).create(
                eq("BRAND"),
                eq("Brand"),
                eq(AttributeType.TEXT),
                eq(true),
                eq(false),
                isNull()
        );
    }

    @Test
    void shouldReturnAttributeById() throws Exception {
        when(attributeService.getById(attributeId)).thenReturn(attribute);

        mockMvc.perform(get("/api/attributes/{id}", attributeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(attributeId.toString()))
                .andExpect(jsonPath("$.code").value("BRAND"))
                .andExpect(jsonPath("$.type").value("TEXT"));

        verify(attributeService).getById(attributeId);
    }

    @Test
    void shouldReturnAllAttributes() throws Exception {
        when(attributeService.getAll()).thenReturn(List.of(attribute));

        mockMvc.perform(get("/api/attributes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].code").value("BRAND"));

        verify(attributeService).getAll();
    }

    @Test
    void shouldRejectAttributeWithBlankCode() throws Exception {
        mockMvc.perform(post("/api/attributes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "   ",
                                  "name": "Brand",
                                  "type": "TEXT",
                                  "required": true,
                                  "multiValue": false
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(attributeService);
    }

    @Test
    void shouldRejectAttributeWithoutType() throws Exception {
        mockMvc.perform(post("/api/attributes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "BRAND",
                                  "name": "Brand",
                                  "required": true,
                                  "multiValue": false
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(attributeService);
    }
}
