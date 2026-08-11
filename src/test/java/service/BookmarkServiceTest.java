package com.arid871.bookmark_manager.service;

import com.arid871.bookmark_manager.model.Bookmark;
import com.arid871.bookmark_manager.repository.BookmarkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookmarkServiceTest {

    @Mock
    private BookmarkRepository bookmarkRepository;

    @Mock
    private com.arid871.bookmark_manager.kafka.BookmarkEventProducer bookmarkEventProducer;

    @InjectMocks
    private BookmarkService bookmarkService;

    private Bookmark bookmark;

    @BeforeEach
    void setUp() {
        bookmark = new Bookmark("https://github.com", "GitHub", "dev");
        bookmark.setId(1L);
    }

    @Test
    void getAllBookmarks_returnsAllBookmarks() {
        Bookmark second = new Bookmark("https://stackoverflow.com", "Stack Overflow", "dev");
        when(bookmarkRepository.findAll()).thenReturn(Arrays.asList(bookmark, second));

        List<Bookmark> result = bookmarkService.getAllBookmarks();

        assertThat(result).hasSize(2);
        verify(bookmarkRepository, times(1)).findAll();
    }

    @Test
    void getBookmarksByTag_returnsFilteredBookmarks() {
        when(bookmarkRepository.findByTag("dev")).thenReturn(List.of(bookmark));

        List<Bookmark> result = bookmarkService.getBookmarksByTag("dev");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTag()).isEqualTo("dev");
    }

    @Test
    void getBookmarkById_whenExists_returnsBookmark() {
        when(bookmarkRepository.findById(1L)).thenReturn(Optional.of(bookmark));

        Optional<Bookmark> result = bookmarkService.getBookmarkById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("GitHub");
    }

    @Test
    void getBookmarkById_whenNotExists_returnsEmpty() {
        when(bookmarkRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Bookmark> result = bookmarkService.getBookmarkById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void createBookmark_savesAndReturnsBookmark() {
        when(bookmarkRepository.save(any(Bookmark.class))).thenReturn(bookmark);

        Bookmark result = bookmarkService.createBookmark(bookmark);

        assertThat(result.getTitle()).isEqualTo("GitHub");
        verify(bookmarkRepository, times(1)).save(bookmark);
    }

    @Test
    void updateBookmark_whenExists_updatesAndReturnsBookmark() {
        Bookmark updated = new Bookmark("https://github.com", "GitHub Updated", "coding");
        when(bookmarkRepository.findById(1L)).thenReturn(Optional.of(bookmark));
        when(bookmarkRepository.save(any(Bookmark.class))).thenReturn(bookmark);

        Optional<Bookmark> result = bookmarkService.updateBookmark(1L, updated);

        assertThat(result).isPresent();
        verify(bookmarkRepository, times(1)).save(any(Bookmark.class));
    }

    @Test
    void updateBookmark_whenNotExists_returnsEmpty() {
        Bookmark updated = new Bookmark("https://github.com", "GitHub Updated", "coding");
        when(bookmarkRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Bookmark> result = bookmarkService.updateBookmark(99L, updated);

        assertThat(result).isEmpty();
        verify(bookmarkRepository, never()).save(any());
    }

    @Test
    void deleteBookmark_whenExists_deletesAndReturnsTrue() {
        when(bookmarkRepository.existsById(1L)).thenReturn(true);

        boolean result = bookmarkService.deleteBookmark(1L);

        assertThat(result).isTrue();
        verify(bookmarkRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteBookmark_whenNotExists_returnsFalse() {
        when(bookmarkRepository.existsById(99L)).thenReturn(false);

        boolean result = bookmarkService.deleteBookmark(99L);

        assertThat(result).isFalse();
        verify(bookmarkRepository, never()).deleteById(any());
    }
}