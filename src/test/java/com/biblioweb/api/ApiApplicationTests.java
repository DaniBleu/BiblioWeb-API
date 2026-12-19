package com.biblioweb.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void allowsTheFrontendOriginsToReadTheApi() throws Exception {
		mockMvc.perform(get("/api/livres").header("Origin", "http://localhost:5500"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));

		mockMvc.perform(get("/api/livres").header("Origin", "http://127.0.0.1:5500"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5500"));
	}

	@Test
	void allowsJsonPostPreflightFromTheFrontend() throws Exception {
		mockMvc.perform(options("/api/livres")
						.header("Origin", "http://localhost:5500")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
	}

	@Test
	void returnsPagedBooksAndDatabaseStatistics() throws Exception {
		mockMvc.perform(get("/api/livres")
						.param("page", "0")
						.param("size", "5")
						.param("sort", "titre"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.contenu.length()").value(5))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.taille").value(5))
				.andExpect(jsonPath("$.total").value(13))
				.andExpect(jsonPath("$.totalPages").value(3));

		mockMvc.perform(get("/api/livres/statistiques"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombreTotal").value(13))
				.andExpect(jsonPath("$.nombreDisponibles").value(11))
				.andExpect(jsonPath("$.nombreEmpruntes").value(2));
	}

	@Test
	void rejectsInvalidPaginationParameters() throws Exception {
		mockMvc.perform(get("/api/livres").param("page", "-1"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/livres").param("size", "51"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/livres").param("sort", "email"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void filtersPagedBooksBySearchAndFavoriteIds() throws Exception {
		mockMvc.perform(get("/api/livres")
						.param("recherche", "paulo")
						.param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(1))
				.andExpect(jsonPath("$.contenu[0].auteur").value("Paulo Coelho"));

		mockMvc.perform(get("/api/livres")
						.param("ids", "1,3")
						.param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(2));
	}
}
