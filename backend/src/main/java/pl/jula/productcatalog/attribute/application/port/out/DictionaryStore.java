package pl.jula.productcatalog.attribute.application.port.out;

import pl.jula.productcatalog.attribute.domain.Dictionary;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DictionaryStore {

    Optional<Dictionary> findById(UUID id);

    Optional<Dictionary> findByCode(String code);

    List<Dictionary> findAll();

    Dictionary save(Dictionary dictionary);
}