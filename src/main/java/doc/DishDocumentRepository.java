package doc;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface DishDocumentRepository extends ElasticsearchRepository<DishDocument, Long> {
    List<DishDocument> findByNameContaining(String name);
}
