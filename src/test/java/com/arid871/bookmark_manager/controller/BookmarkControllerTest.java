package com.arid871.bookmark_manager.controller;

import com.arid871.bookmark_manager.model.Bookmark;
import com.arid871.bookmark_manager.service.BookmarkService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookmarkController.class)
class BookmarkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookmarkService bookmarkService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getBookmarks_returnsList() throws Exception {
        Bookmark bookmark = new Bookmark("https://github.com", "GitHub", "dev");
        bookmark.setId(1L);
        when(bookmarkService.getAllBookmarks()).thenReturn(List.of(bookmark));

        mockMvc.perform(get("/api/bookmarks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("GitHub"));
    }

    @Test
    void getBookmarkById_whenExists_returnsBookmark() throws Exception {
        Bookmark bookmark = new Bookmark("https://github.com", "GitHub", "dev");
        bookmark.setId(1L);
        when(bookmarkService.getBookmarkById(1L)).thenReturn(Optional.of(bookmark));

        mockMvc.perform(get("/api/bookmarks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("GitHub"));
    }

    @Test
    void getBookmarkById_whenNotExists_returns404() throws Exception {
        when(bookmarkService.getBookmarkById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/bookmarks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBookmark_returnsCreatedBookmark() throws Exception {
        Bookmark bookmark = new Bookmark("https://github.com", "GitHub", "dev");
        bookmark.setId(1L);
        when(bookmarkService.createBookmark(any())).thenReturn(bookmark);

        mockMvc.perform(post("/api/bookmarks")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(bookmark)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("GitHub"));
    }

    @Test
    void deleteBookmark_whenExists_returns204() throws Exception {
        when(bookmarkService.deleteBookmark(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/bookmarks/1"))
                .andExpect(status().isNoContent());
    }
}