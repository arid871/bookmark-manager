package com.arid871.bookmark_manager.repository;

import com.arid871.bookmark_manager.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByTag(String tag);
}