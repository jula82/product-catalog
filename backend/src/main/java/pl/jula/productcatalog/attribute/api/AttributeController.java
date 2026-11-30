
package pl.jula.productcatalog.attribute.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.jula.productcatalog.attribute.api.dto.AttributeResponse;
import pl.jula.productcatalog.attribute.api.dto.CreateAttributeRequest;
import pl.jula.productcatalog.attribute.api.dto.UpdateAttributeRequest;
import pl.jula.productcatalog.attribute.api.mapper.AttributeApiMapper;
import pl.jula.productcatalog.attribute.application.AttributeService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attributes")
public class AttributeController {

    private final AttributeService attributeService;
    private final AttributeApiMapper mapper;

    public AttributeController(
            AttributeService attributeService,
            AttributeApiMapper mapper
    ) {
        this.attributeService = attributeService;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttributeResponse create(
            @Valid @RequestBody CreateAttributeRequest request
    ) {
        return mapper.toResponse(
                attributeService.create(
                        request.code(),
                        request.name(),
                        request.type(),
                        request.required(),
                        request.multiValue(),
                        request.dictionaryId()
                )
        );
    }

    @PutMapping("/{id}")
    public AttributeResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAttributeRequest request
    ) {
        return mapper.toResponse(
                attributeService.update(
                        id,
                        request.name(),
                        request.type(),
                        request.required(),
                        request.multiValue(),
                        request.dictionaryId()
                )
        );
    }

    @GetMapping("/{id}")
    public AttributeResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(attributeService.getById(id));
    }

    @GetMapping
    public List<AttributeResponse> getAll() {
        return attributeService.getAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
