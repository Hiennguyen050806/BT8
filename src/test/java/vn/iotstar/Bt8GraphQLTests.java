package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureGraphQlTester
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bt8testdb;DB_CLOSE_DELAY=-1"
})
class Bt8GraphQLTests {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testProductsByPriceAscAndByCategory() {
        List<Double> prices = graphQlTester.document("""
                        query {
                            productsByPriceAsc {
                                productId
                                productName
                                unitPrice
                            }
                        }
                        """)
                .execute()
                .path("productsByPriceAsc[*].unitPrice")
                .entityList(Double.class)
                .get();

        assertThat(prices).isNotEmpty();
        assertThat(prices).isSorted();

        Long firstCatId = graphQlTester.document("""
                        query {
                            categories {
                                categoryId
                            }
                        }
                        """)
                .execute()
                .path("categories[0].categoryId")
                .entity(Long.class)
                .get();

        List<Long> catIds = graphQlTester.document("""
                        query($catId: ID!) {
                            productsByCategory(categoryId: $catId) {
                                productId
                                category {
                                    categoryId
                                }
                            }
                        }
                        """)
                .variable("catId", firstCatId)
                .execute()
                .path("productsByCategory[*].category.categoryId")
                .entityList(Long.class)
                .get();

        assertThat(catIds).isNotEmpty();
        assertThat(catIds).allMatch(id -> id.equals(firstCatId));
    }

    @Test
    void testCategoryCrudAndPagination() {
        Long createdId = graphQlTester.document("""
                        mutation($input: CategoryInput!) {
                            createCategory(input: $input) {
                                categoryId
                                categoryName
                            }
                        }
                        """)
                .variable("input", Map.of("categoryName", "Gaming Gear Test", "icon", "fa-solid fa-gamepad"))
                .execute()
                .path("createCategory.categoryId")
                .entity(Long.class)
                .get();

        assertThat(createdId).isNotNull();

        Integer total = graphQlTester.document("""
                        query($keyword: String) {
                            categoriesPage(keyword: $keyword, page: 0, size: 5) {
                                totalElements
                                content {
                                    categoryId
                                    categoryName
                                }
                            }
                        }
                        """)
                .variable("keyword", "Gaming Gear")
                .execute()
                .path("categoriesPage.totalElements")
                .entity(Integer.class)
                .get();

        assertThat(total).isEqualTo(1);

        String updatedName = graphQlTester.document("""
                        mutation($id: ID!, $input: CategoryInput!) {
                            updateCategory(id: $id, input: $input) {
                                categoryName
                            }
                        }
                        """)
                .variable("id", createdId)
                .variable("input", Map.of("categoryName", "Gaming Gear Updated", "icon", "fa-solid fa-gamepad"))
                .execute()
                .path("updateCategory.categoryName")
                .entity(String.class)
                .get();

        assertThat(updatedName).isEqualTo("Gaming Gear Updated");

        Boolean deleted = graphQlTester.document("""
                        mutation($id: ID!) {
                            deleteCategory(id: $id)
                        }
                        """)
                .variable("id", createdId)
                .execute()
                .path("deleteCategory")
                .entity(Boolean.class)
                .get();

        assertThat(deleted).isTrue();
    }

    @Test
    void testProductCrudAndPagination() {
        Long firstCatId = graphQlTester.document("query { categories { categoryId } }")
                .execute()
                .path("categories[0].categoryId")
                .entity(Long.class)
                .get();

        Long createdProdId = graphQlTester.document("""
                        mutation($input: ProductInput!) {
                            createProduct(input: $input) {
                                productId
                                productName
                            }
                        }
                        """)
                .variable("input", Map.of(
                        "productName", "Test GraphQL Product",
                        "quantity", 15,
                        "unitPrice", 2500000.0,
                        "images", "",
                        "description", "Mô tả test",
                        "discount", 5.0,
                        "status", 1,
                        "categoryId", firstCatId
                ))
                .execute()
                .path("createProduct.productId")
                .entity(Long.class)
                .get();

        assertThat(createdProdId).isNotNull();

        Integer found = graphQlTester.document("""
                        query($keyword: String) {
                            productsPage(keyword: $keyword, page: 0, size: 5) {
                                totalElements
                            }
                        }
                        """)
                .variable("keyword", "Test GraphQL")
                .execute()
                .path("productsPage.totalElements")
                .entity(Integer.class)
                .get();

        assertThat(found).isEqualTo(1);

        Boolean deleted = graphQlTester.document("""
                        mutation($id: ID!) {
                            deleteProduct(id: $id)
                        }
                        """)
                .variable("id", createdProdId)
                .execute()
                .path("deleteProduct")
                .entity(Boolean.class)
                .get();

        assertThat(deleted).isTrue();
    }

    @Test
    void testThymeleafViewsRender() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nguyễn Lê Minh Hiển")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("24110015")));

        mockMvc.perform(get("/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("categoriesPage")));

        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("productsPage")));

        mockMvc.perform(get("/rest/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/api/category")));

        mockMvc.perform(get("/rest/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/api/product")));

        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"status\":true")));

        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"status\":true")));
    }
}
