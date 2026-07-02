package ru.mediasoft.cityguide.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.mediasoft.cityguide.dto.AttractionDetailDto;
import ru.mediasoft.cityguide.dto.AttractionListItemDto;
import ru.mediasoft.cityguide.dto.CreateReviewRequest;
import ru.mediasoft.cityguide.dto.ReviewDto;
import ru.mediasoft.cityguide.exception.AttractionNotFoundException;
import ru.mediasoft.cityguide.service.AttractionService;
import ru.mediasoft.cityguide.service.ReviewService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({AttractionController.class, ReviewController.class})
class AttractionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AttractionService attractionService;

    @MockBean
    private ReviewService reviewService;

    @Test
    void search_returnsOk_withDefaultParams() throws Exception {
        AttractionListItemDto item = new AttractionListItemDto(
                1L, "Ладья", "MONUMENT", "Самара", 53.2038, 50.1173, 0.5, 4.5, 2L
        );
        when(attractionService.search(any())).thenReturn(List.of(item));

        mockMvc.perform(get("/api/attractions")
                        .param("lat", "53.2")
                        .param("lon", "50.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ладья"))
                .andExpect(jsonPath("$[0].avgRating").value(4.5));
    }

    @Test
    void search_returnsBadRequest_whenLatMissing() throws Exception {
        mockMvc.perform(get("/api/attractions").param("lon", "50.1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOne_returnsOk_whenExists() throws Exception {
        AttractionDetailDto dto = new AttractionDetailDto(
                1L, "Ладья", "MONUMENT", "Самара", 53.2038, 50.1173, 4.5, 2L
        );
        when(attractionService.getById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/attractions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ладья"));
    }

    @Test
    void getOne_returnsNotFound_whenMissing() throws Exception {
        when(attractionService.getById(99L)).thenThrow(new AttractionNotFoundException(99L));

        mockMvc.perform(get("/api/attractions/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addReview_returnsCreated_onValidRequest() throws Exception {
        CreateReviewRequest request = new CreateReviewRequest("user1", 5, "Отлично!");
        ReviewDto response = new ReviewDto(1L, 1L, "user1", 5, "Отлично!", LocalDateTime.now());
        when(reviewService.addReview(eq(1L), any())).thenReturn(response);

        mockMvc.perform(post("/api/attractions/1/reviews")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));
    }

    @Test
    void addReview_returnsBadRequest_whenRatingOutOfRange() throws Exception {
        CreateReviewRequest request = new CreateReviewRequest("user1", 7, "текст");

        mockMvc.perform(post("/api/attractions/1/reviews")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
