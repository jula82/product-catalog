
package pl.jula.productcatalog.attribute.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pl.jula.productcatalog.attribute.api.mapper.DictionaryApiMapper;
import pl.jula.productcatalog.attribute.api.mapper.DictionaryValueApiMapper;
import pl.jula.productcatalog.attribute.application.DictionaryService;
import pl.jula.productcatalog.attribute.domain.Dictionary;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DictionaryController.class)
@Import({
        DictionaryApiMapper.class,
        DictionaryValueApiMapper.class
})
class DictionaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DictionaryService dictionaryService;

    private UUID dictionaryId;
    private UUID valueId;
    private Dictionary dictionary;
    private DictionaryValue dictionaryValue;

    @BeforeEach
    void setUp() {
        dictionaryId = UUID.randomUUID();
        valueId = UUID.randomUUID();

        dictionary = new Dictionary(
                dictionaryId,
                "COLORS",
                "Colors"
        );

        dictionaryValue = new DictionaryValue(
                valueId,
                dictionaryId,
                "Red"
        );
    }

    @Test
    void shouldCreateDictionary() throws Exception {
        when(dictionaryService.createDictionary("COLORS", "Colors"))
                .thenReturn(dictionary);

        mockMvc.perform(post("/api/dictionaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "COLORS",
                                  "name": "Colors"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(dictionaryId.toString()))
                .andExpect(jsonPath("$.code").value("COLORS"))
                .andExpect(jsonPath("$.name").value("Colors"));

        verify(dictionaryService).createDictionary("COLORS", "Colors");
    }

    @Test
    void shouldReturnAllDictionaries() throws Exception {
        when(dictionaryService.getAllDictionaries())
                .thenReturn(List.of(dictionary));

        mockMvc.perform(get("/api/dictionaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].code").value("COLORS"));

        verify(dictionaryService).getAllDictionaries();
    }

    @Test
    void shouldReturnDictionaryById() throws Exception {
        when(dictionaryService.getDictionary(dictionaryId))
                .thenReturn(dictionary);

        mockMvc.perform(get("/api/dictionaries/{id}", dictionaryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dictionaryId.toString()))
                .andExpect(jsonPath("$.code").value("COLORS"))
                .andExpect(jsonPath("$.name").value("Colors"));

        verify(dictionaryService).getDictionary(dictionaryId);
    }

    @Test
    void shouldAddDictionaryValue() throws Exception {
        when(dictionaryService.addValue(dictionaryId, "Red"))
                .thenReturn(dictionaryValue);

        mockMvc.perform(post("/api/dictionaries/{id}/values", dictionaryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "value": "Red"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(valueId.toString()))
                .andExpect(jsonPath("$.dictionaryId").value(dictionaryId.toString()))
                .andExpect(jsonPath("$.value").value("Red"));

        verify(dictionaryService).addValue(dictionaryId, "Red");
    }

    @Test
    void shouldReturnDictionaryValues() throws Exception {
        when(dictionaryService.getValues(dictionaryId))
                .thenReturn(List.of(dictionaryValue));

        mockMvc.perform(get("/api/dictionaries/{id}/values", dictionaryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].value").value("Red"))
                .andExpect(jsonPath("$[0].dictionaryId").value(dictionaryId.toString()));

        verify(dictionaryService).getValues(dictionaryId);
    }

    @Test
    void shouldRejectDictionaryWithBlankCode() throws Exception {
        mockMvc.perform(post("/api/dictionaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "   ",
                                  "name": "Colors"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(dictionaryService);
    }

    @Test
    void shouldRejectBlankDictionaryValue() throws Exception {
        mockMvc.perform(post("/api/dictionaries/{id}/values", dictionaryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "value": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(dictionaryService);
    }
}
