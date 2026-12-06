package com.elibrary.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.elibrary.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BorrowApiTest extends PostgresIntegrationTest {

	private static final String BOOK_ID = "11111111-1111-1111-1111-111111111104";
	private static final String USER_ID = "alice";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void borrowThenBookBecomesUnavailable() throws Exception {
		mockMvc.perform(post("/users/{userId}/borrows", USER_ID)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"bookId\":\"" + BOOK_ID + "\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.bookId").value(BOOK_ID))
				.andExpect(jsonPath("$.userId").value(USER_ID));

		mockMvc.perform(get("/books/{id}", BOOK_ID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.available").value(false));
	}

	@Test
	void returnThenBookBecomesAvailable() throws Exception {
		mockMvc.perform(post("/users/{userId}/borrows", USER_ID)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"bookId\":\"" + BOOK_ID + "\"}"))
				.andExpect(status().isCreated());

		mockMvc.perform(delete("/users/{userId}/borrows/{bookId}", USER_ID, BOOK_ID))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/books/{id}", BOOK_ID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.available").value(true));
	}
}
