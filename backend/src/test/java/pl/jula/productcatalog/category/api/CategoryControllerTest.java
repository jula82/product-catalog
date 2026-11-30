
package pl.jula.productcatalog.category.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pl.jula.productcatalog.category.api.mapper.CategoryApiMapper;
import pl.jula.productcatalog.category.application.CategoryService;
import pl.jula.productcatalog.category.domain.Category;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@Import(CategoryApiMapper.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    private UUID categoryId;
    private UUID parentId;
    private UUID attributeId;
    private Category category;

    @BeforeEach
    void setUp() {
        categoryId = UUID.randomUUID();
        parentId = UUID.randomUUID();
        attributeId = UUID.randomUUID();

        category = new Category(
                categoryId,
                "Electronics",
                parentId,
                Set.of(attributeId)
        );
    }

    @Test
    void shouldCreateCategory() throws Exception {
        Category created = new Category(
                categoryId,
                "Electronics",
                null,
                Set.of()
        );

        when(categoryService.create("Electronics", null))
                .thenReturn(created);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Electronics"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(categoryId.toString()))
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.parentId").doesNotExist())
                .andExpect(jsonPath("$.attributeIds").isEmpty());

        verify(categoryService).create("Electronics", null);
    }

    @Test
    void shouldReturnCategoryById() throws Exception {
        when(categoryService.getById(categoryId)).thenReturn(category);

        mockMvc.perform(get("/api/categories/{id}", categoryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoryId.toString()))
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.parentId").value(parentId.toString()))
                .andExpect(jsonPath("$.attributeIds[0]").value(attributeId.toString()));

        verify(categoryService).getById(categoryId);
    }

    @Test
    void shouldReturnAllCategories() throws Exception {
        when(categoryService.getAll()).thenReturn(List.of(category));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Electronics"));

        verify(categoryService).getAll();
    }

    @Test
    void shouldRenameCategory() throws Exception {
        Category renamed = new Category(
                categoryId,
                "Consumer Electronics",
                parentId,
                Set.of(attributeId)
        );

        when(categoryService.rename(categoryId, "Consumer Electronics"))
                .thenReturn(renamed);

        mockMvc.perform(patch("/api/categories/{id}/name", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Consumer Electronics"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Consumer Electronics"));

        verify(categoryService).rename(categoryId, "Consumer Electronics");
    }

    @Test
    void shouldAssignAttributeToCategory() throws Exception {
        when(categoryService.assignAttribute(categoryId, attributeId))
        .thenReturn(category);

when(categoryService.getById(categoryId)).thenReturn(category);

        mockMvc.perform(post("/api/categories/{id}/attributes", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "attributeId": "%s"
                                }
                                """.formatted(attributeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoryId.toString()))
                .andExpect(jsonPath("$.attributeIds[0]").value(attributeId.toString()));

        verify(categoryService).assignAttribute(categoryId, attributeId);
        verify(categoryService).getById(categoryId);
    }

    @Test
    void shouldRejectCategoryWithBlankName() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectAssigningAttributeWithoutId() throws Exception {
        mockMvc.perform(post("/api/categories/{id}/attributes", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }
}
