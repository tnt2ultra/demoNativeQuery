package ru.anri.example.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ru.anri.example.model.Item;
import ru.anri.example.repository.ItemRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
public class ItemService {

    @PersistenceContext
    private EntityManager entityManager;

    private final ItemRepository itemRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public ItemService(ItemRepository itemRepository, ObjectMapper objectMapper) {
        this.itemRepository = itemRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void loadItemsFromJson() {
        try {
            var resource = new ClassPathResource("data.json");
            List<Item> items = objectMapper.readValue(
                    resource.getInputStream(),
                    new TypeReference<List<Item>>() {}
            );

            for (Item item : items) {
                entityManager.createNativeQuery("INSERT INTO items (id, name) VALUES (?, ?)")
                        .setParameter(1, item.getId())
                        .setParameter(2, item.getName())
                        .executeUpdate();
            }

            // Обновить sequence, если используете GenerationType.SEQUENCE
            updateSequence();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке данных из JSON", e);
        }
    }

    private void updateSequence() {
        Long maxId = itemRepository.maxId();
        if (maxId == null) maxId = 0L;

        String sql = "SELECT setval('item_id_seq', ?)";
        entityManager.createNativeQuery(sql)
                .setParameter(1, maxId + 1)
                .getSingleResult(); // ✅ Правильно для SELECT
    }

    public Item createItemByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        return itemRepository.save(new Item(name)); // id будет сгенерирован
    }

    public void saveItem(Item item) {
        if (item.getId() == null) {
            throw new IllegalArgumentException("ID must not be null");
        }
        if (item.getName() == null || item.getName().isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        itemRepository.save(item);
    }
}
