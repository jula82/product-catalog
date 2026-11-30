package pl.jula.productcatalog.attribute.api.mapper;

import org.springframework.stereotype.Component;
import pl.jula.productcatalog.attribute.api.dto.DictionaryValueResponse;
import pl.jula.productcatalog.attribute.domain.DictionaryValue;

@Component
public class DictionaryValueApiMapper {

    public DictionaryValueResponse toResponse(DictionaryValue dictionaryValue) {
        return new DictionaryValueResponse(
                dictionaryValue.id(),
                dictionaryValue.dictionaryId(),
                dictionaryValue.value()
        );
    }
}