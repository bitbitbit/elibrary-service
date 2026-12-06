package com.elibrary.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.elibrary.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookApiTest extends PostgresIntegrationTest {

	private static final int TEST_LIBRARY_SIZE = 5;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void listBooksReturnsSeededCatalog() throws Exception {
		mockMvc.perform(get("/books"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(TEST_LIBRARY_SIZE)))
				.andExpect(jsonPath("$[0].id").exists())
				.andExpect(jsonPath("$[0].title").exists())
				.andExpect(jsonPath("$[0].author").doesNotExist())
				.andExpect(jsonPath("$[0].available").doesNotExist());
	}

	@Test
	void getBookReturnsBookDetails() throws Exception {
		mockMvc.perform(get("/books/{id}", "11111111-1111-1111-1111-111111111101"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("The Hobbit"))
				.andExpect(jsonPath("$.available").value(true));
	}

	@Test
	void getMissingBookReturns404() throws Exception {
		mockMvc.perform(get("/books/{id}", "99999999-9999-9999-9999-999999999999"))
				.andExpect(status().isNotFound());
	}
}
