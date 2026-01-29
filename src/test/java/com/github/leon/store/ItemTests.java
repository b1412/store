package com.github.leon.store;

import com.github.leon.store.entity.Item;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ItemTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void shouldReturnAllItems() throws Exception {
        //given
        createTestItems();

        //when
        var result = mockMvc.perform(get("/items"));

        //then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.[*]", hasSize(2)))

                .andExpect(jsonPath("$.[0].id").exists())
                .andExpect(jsonPath("$.[0].name").value("item1"))
                .andExpect(jsonPath("$.[0].unitPrice").value("1.11"))

                .andExpect(jsonPath("$.[1].id").exists())
                .andExpect(jsonPath("$.[1].name").value("item2"))
                .andExpect(jsonPath("$.[1].unitPrice").value("2.22"));
    }

    @Test
    public void createItemSuccessfully() throws Exception {
        //when
        var body = """
                {
                "name":"item",
                "unitPrice":"1.11"
                }
                """;
        var result = mockMvc.perform(post("/items").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("item"))
                .andExpect(jsonPath("$.unitPrice").value("1.11"));

    }

    @Test
    public void createItemFailedWithInvalidJson() throws Exception {
        //when
        var body = """
                {
                "name":"item"
                "unitPrice":"1.11"
                }
                """;
        var result = mockMvc.perform(post("/items").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("JSON parse error")));
    }

    @Test
    public void createItemFailedWhenNameIsMissing() throws Exception {
        //when
        var body = """
                {
                "unitPrice":"1.23"
                }
                """;
        var result = mockMvc.perform(post("/items").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));
        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid parameter(s)."))
                .andExpect(jsonPath("$.errorFields[*]", hasSize(1)))
                .andExpect(jsonPath("$.errorFields[0].field").value("name"))
                .andExpect(jsonPath("$.errorFields[0].message").value("must not be empty"));
    }

    @Test
    public void createItemFailedWhenUnitPriceIsMissing() throws Exception {
        //when
        var body = """
                {
                "name": "item"
                }
                """;
        var result = mockMvc.perform(post("/items").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid parameter(s)."))
                .andExpect(jsonPath("$.errorFields[*]", hasSize(1)))
                .andExpect(jsonPath("$.errorFields[0].field").value("unitPrice"))
                .andExpect(jsonPath("$.errorFields[0].message").value("must not be null"));
    }

    @Test
    public void createItemFailedWhenUnitPriceIsNotNumber() throws Exception {
        //when
        var body = """
                {
                "name":"item",
                "unitPrice":"price"
                }
                """;
        var result = mockMvc.perform(post("/items").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot deserialize value of type `java.math.BigDecimal` from String \"price\"")));
    }

    @Test
    public void createItemFailedWhenUnitPriceFractionalDigitsOutOfBound() throws Exception {
        //when
        var body = """
                {
                "name":"item",
                "unitPrice":"1.234"
                }
                """;
        var result = mockMvc.perform(post("/items").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));


        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid parameter(s)."))
                .andExpect(jsonPath("$.errorFields[*]", hasSize(1)))
                .andExpect(jsonPath("$.errorFields[0].field").value("unitPrice"))
                .andExpect(jsonPath("$.errorFields[0].message", containsString("numeric value out of bounds (<6 digits>.<2 digits> expected)")));
    }

    @Test
    public void updateItemSuccessfully() throws Exception {
        //given
        var item = new Item();
        item.setName("item1");
        item.setUnitPrice(BigDecimal.valueOf(1.11));
        entityManager.persist(item);
        entityManager.flush();

        //when
        var body = String.format("""
                {
                "name":"item1-updated",
                "unitPrice":"2.34",
                "version":"%d"
                }
                """, item.getVersion());
        var result = mockMvc.perform(put("/items/%d".formatted(item.getId()))
                .content(body)
                .contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(item.getId()))
                .andExpect(jsonPath("$.name").value("item1-updated"))
                .andExpect(jsonPath("$.unitPrice").value("2.34"))
                .andExpect(jsonPath("$.version").exists());
    }

    @Test
    public void updateItemFailedWhenVersionMismatch() throws Exception {
        //given
        var item = new Item();
        item.setName("item1");
        item.setUnitPrice(BigDecimal.valueOf(1.11));
        entityManager.persist(item);
        entityManager.flush();

        //when
        var body = """
                {
                "name":"item1-updated",
                "unitPrice":"2.34",
                "version":"999"
                }
                """;
        var result = mockMvc.perform(put("/items/%d".formatted(item.getId()))
                .content(body)
                .contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Item has been modified, please retry."));
    }

    private List<Item> createTestItems() {
        var item1 = new Item();
        item1.setName("item1");
        item1.setUnitPrice(BigDecimal.valueOf(1.11));
        entityManager.persist(item1);

        var item2 = new Item();
        item2.setName("item2");
        item2.setUnitPrice(BigDecimal.valueOf(2.22));
        entityManager.persist(item2);
        return List.of(item1, item2);
    }
}
