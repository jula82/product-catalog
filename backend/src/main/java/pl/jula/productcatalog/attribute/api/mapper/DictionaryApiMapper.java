package pl.jula.productcatalog.attribute.api.mapper;

import org.springframework.stereotype.Component;
import pl.jula.productcatalog.attribute.api.dto.DictionaryResponse;
import pl.jula.productcatalog.attribute.domain.Dictionary;

@Component
public class DictionaryApiMapper {

    public DictionaryResponse toResponse(Dictionary dictionary) {
        return new DictionaryResponse(
                dictionary.id(),
                dictionary.code(),
                dictionary.name()
        );
    }
}