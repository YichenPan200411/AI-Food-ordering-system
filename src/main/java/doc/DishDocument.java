package doc;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

@Data
@Document(indexName = "dish")
public class DishDocument {
    @Id
    private Long id;
    private String name;
    private String description;
    private String tags;
    private Integer spicyLevel;

}

