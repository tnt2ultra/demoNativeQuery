package ru.anri.example.controller;

import ru.anri.example.model.Item;
import ru.anri.example.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    @Autowired
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    public ResponseEntity<String> createItem(@Valid @RequestBody Item item) {
        itemService.saveItem(item);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Item with ID " + item.getId() + " created successfully.");
    }
}