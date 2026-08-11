package com.arid871.bookmark_manager.service;

import com.arid871.bookmark_manager.model.Bookmark;
import com.arid871.bookmark_manager.repository.BookmarkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;

    @Autowired
    public BookmarkService(BookmarkRepository bookmarkRepository) {
        this.bookmarkRepository = bookmarkRepository;
    }

    public List<Bookmark> getAllBookmarks() {
        return bookmarkRepository.findAll();
    }

    public List<Bookmark> getBookmarksByTag(String tag) {
        return bookmarkRepository.findByTag(tag);
    }

    public Optional<Bookmark> getBookmarkById(Long id) {
        return bookmarkRepository.findById(id);
    }

    public Bookmark createBookmark(Bookmark bookmark) {
        return bookmarkRepository.save(bookmark);
    }

    public Optional<Bookmark> updateBookmark(Long id, Bookmark updatedBookmark) {
        return bookmarkRepository.findById(id).map(existing -> {
            existing.setUrl(updatedBookmark.getUrl());
            existing.setTitle(updatedBookmark.getTitle());
            existing.setTag(updatedBookmark.getTag());
            return bookmarkRepository.save(existing);
        });
    }

    public boolean deleteBookmark(Long id) {
        if (bookmarkRepository.existsById(id)) {
            bookmarkRepository.deleteById(id);
            return true;
        }
        return false;
    }
}