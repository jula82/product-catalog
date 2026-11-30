package pl.jula.productcatalog.attribute.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.jula.productcatalog.attribute.api.dto.AddDictionaryValueRequest;
import pl.jula.productcatalog.attribute.api.dto.DictionaryResponse;
import pl.jula.productcatalog.attribute.api.dto.DictionaryValueResponse;
import pl.jula.productcatalog.attribute.api.dto.CreateDictionaryRequest;
import pl.jula.productcatalog.attribute.api.mapper.DictionaryApiMapper;
import pl.jula.productcatalog.attribute.api.mapper.DictionaryValueApiMapper;
import pl.jula.productcatalog.attribute.application.DictionaryService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/dictionaries")
public class DictionaryController {

    private final DictionaryService dictionaryService;
    private final DictionaryApiMapper dictionaryMapper;
    private final DictionaryValueApiMapper valueMapper;

    public DictionaryController(
            DictionaryService dictionaryService,
            DictionaryApiMapper dictionaryMapper,
            DictionaryValueApiMapper valueMapper
    ) {
        this.dictionaryService = dictionaryService;
        this.dictionaryMapper = dictionaryMapper;
        this.valueMapper = valueMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DictionaryResponse create(
            @Valid @RequestBody CreateDictionaryRequest request
    ) {
        return dictionaryMapper.toResponse(
                dictionaryService.createDictionary(
                        request.code(),
                        request.name()
                )
        );
    }

    @GetMapping
    public List<DictionaryResponse> getAll() {
        return dictionaryService.getAllDictionaries()
                .stream()
                .map(dictionaryMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public DictionaryResponse getById(@PathVariable UUID id) {
        return dictionaryMapper.toResponse(
                dictionaryService.getDictionary(id)
        );
    }

    @PostMapping("/{id}/values")
    @ResponseStatus(HttpStatus.CREATED)
    public DictionaryValueResponse addValue(
            @PathVariable UUID id,
            @Valid @RequestBody AddDictionaryValueRequest request
    ) {
        return valueMapper.toResponse(
                dictionaryService.addValue(id, request.value())
        );
    }

    @GetMapping("/{id}/values")
    public List<DictionaryValueResponse> getValues(@PathVariable UUID id) {
        return dictionaryService.getValues(id)
                .stream()
                .map(valueMapper::toResponse)
                .toList();
    }
}