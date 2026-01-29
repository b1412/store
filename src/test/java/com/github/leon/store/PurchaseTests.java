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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PurchaseTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void createPurchaseSuccessfully() throws Exception {
        //given
        var items = createTestItems();
        var item1Id = items.get(0).getId();
        var item2Id = items.get(1).getId();

        //when
        var body = String.format("""
                {
                "lineItems":[
                    {
                        "itemId":"%d",
                        "quantity":"2"
                    },
                    {
                        "itemId":"%d",
                         "quantity":"3"
                    }
                ]
                }
                """, item1Id, item2Id);
        var result = mockMvc.perform(post("/purchases").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())

                .andExpect(jsonPath("$.lineItems.[0].itemId").exists())
                .andExpect(jsonPath("$.lineItems.[0].itemName").value("item1"))
                .andExpect(jsonPath("$.lineItems.[0].unitPrice").value(BigDecimal.valueOf(1.11)))
                .andExpect(jsonPath("$.lineItems.[0].quantity").value(2))
                .andExpect(jsonPath("$.lineItems.[0].subTotal").value(BigDecimal.valueOf(2.22)))

                .andExpect(jsonPath("$.lineItems.[1].itemId").exists())
                .andExpect(jsonPath("$.lineItems.[1].itemName").value("item2"))
                .andExpect(jsonPath("$.lineItems.[1].unitPrice").value(BigDecimal.valueOf(2.22)))
                .andExpect(jsonPath("$.lineItems.[1].quantity").value(3))
                .andExpect(jsonPath("$.lineItems.[1].subTotal").value(BigDecimal.valueOf(6.66)))

                .andExpect(jsonPath("$.totalCost").value(BigDecimal.valueOf(8.88)));
    }

    @Test
    public void createPurchaseFailedWhenDiscountNegative() throws Exception {
        //given
        var items = createTestItems();
        var item1Id = items.get(0).getId();
        var item2Id = items.get(1).getId();

        //when
        var body = String.format("""
                {
                  "lineItems":[
                    {
                        "itemId":"%d",
                        "quantity":"2"
                    },
                    {
                        "itemId":"%d",
                         "quantity":"3"
                    }
                ],
                  "discount":"-0.01"
                }
                """, item1Id, item2Id);
        var result = mockMvc.perform(post("/purchases").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid parameter(s)."))
                .andExpect(jsonPath("$.errorFields[*]", hasSize(1)))
                .andExpect(jsonPath("$.errorFields[0].field").value("discount"))
                .andExpect(jsonPath("$.errorFields[0].message").value("must be greater than 0.0"));
    }

    @Test
    public void createPurchaseFailedWhenDiscountExceedsTotal() throws Exception {
        //given
        var items = createTestItems();
        var item1Id = items.get(0).getId();
        var item2Id = items.get(1).getId();

        //when
        var body = String.format("""
                {
                  "lineItems":[
                    {
                        "itemId":"%d",
                        "quantity":"2"
                    },
                    {
                        "itemId":"%d",
                         "quantity":"3"
                    }
                ],
                  "discount":"100.00"
                }
                """, item1Id, item2Id);
        var result = mockMvc.perform(post("/purchases").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Discount cannot be greater than total cost"));
    }

    @Test
    public void createPurchaseSuccessfullyWithDiscount() throws Exception {
        //given
        var item1 = new Item();
        item1.setName("item1");
        item1.setUnitPrice(BigDecimal.valueOf(10.00));
        entityManager.persist(item1);

        var item2 = new Item();
        item2.setName("item2");
        item2.setUnitPrice(BigDecimal.valueOf(20.00));
        entityManager.persist(item2);

        var item3 = new Item();
        item3.setName("item3");
        item3.setUnitPrice(BigDecimal.valueOf(30.00));
        entityManager.persist(item3);

        //when
        var body = String.format("""
                {
                "lineItems":[
                    {
                        "itemId":"%d",
                        "quantity":"1"
                    },
                    {
                        "itemId":"%d",
                         "quantity":"1"
                    },
                    {
                        "itemId":"%d",
                         "quantity":"1"
                    }
                ],
                "discount":"10"
                }
                """, item1.getId(), item2.getId(), item3.getId());
        var result = mockMvc.perform(post("/purchases").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())

                .andExpect(jsonPath("$.lineItems.[0].itemId").exists())
                .andExpect(jsonPath("$.lineItems.[0].itemName").value("item1"))
                .andExpect(jsonPath("$.lineItems.[0].unitPrice").value(BigDecimal.valueOf(10.00)))
                .andExpect(jsonPath("$.lineItems.[0].quantity").value(1))
                .andExpect(jsonPath("$.lineItems.[0].subTotal").value(BigDecimal.valueOf(8.33)))
                .andExpect(jsonPath("$.lineItems.[0].discount").value(BigDecimal.valueOf(1.67)))

                .andExpect(jsonPath("$.lineItems.[1].itemId").exists())
                .andExpect(jsonPath("$.lineItems.[1].itemName").value("item2"))
                .andExpect(jsonPath("$.lineItems.[1].unitPrice").value(BigDecimal.valueOf(20.00)))
                .andExpect(jsonPath("$.lineItems.[1].quantity").value(1))
                .andExpect(jsonPath("$.lineItems.[1].subTotal").value(BigDecimal.valueOf(16.67)))
                .andExpect(jsonPath("$.lineItems.[1].discount").value(BigDecimal.valueOf(3.33)))

                .andExpect(jsonPath("$.lineItems.[2].itemId").exists())
                .andExpect(jsonPath("$.lineItems.[2].itemName").value("item3"))
                .andExpect(jsonPath("$.lineItems.[2].unitPrice").value(BigDecimal.valueOf(30.00)))
                .andExpect(jsonPath("$.lineItems.[2].quantity").value(1))
                .andExpect(jsonPath("$.lineItems.[2].subTotal").value(BigDecimal.valueOf(25.00)))
                .andExpect(jsonPath("$.lineItems.[2].discount").value(BigDecimal.valueOf(5.00)))

                .andExpect(jsonPath("$.totalCost").value(BigDecimal.valueOf(50.00)));
    }

    @Test
    public void shouldReturnBadRequestWhenLineItemsIsEmpty() throws Exception {
        //when
        var body = """
                {
                "lineItems":[]
                }
                """;
        var result = mockMvc.perform(post("/purchases").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid parameter(s)."))
                .andExpect(jsonPath("$.errorFields[*]", hasSize(1)))
                .andExpect(jsonPath("$.errorFields[0].field").value("lineItems"))
                .andExpect(jsonPath("$.errorFields[0].message").value("must not be empty"));
    }

    @Test
    public void shouldReturnBadRequestWhenItemIdNotExist() throws Exception {
        //when
        var body = """
                {
                "lineItems":[
                    {
                        "itemId":"1",
                        "quantity":"2"
                    }
                ]
                }
                """;
        var result = mockMvc.perform(post("/purchases").content(body).contentType(MediaType.APPLICATION_JSON_VALUE));

        //then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("item not found, id is 1"));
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
