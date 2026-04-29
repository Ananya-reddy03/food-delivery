//package com.foodapp.backend.repository;
//
//
//import com.foodapp.backend.documents.MenuItemDocument;
//import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
//
//import java.util.List;
//
//public interface MenuItemSearchRepository
//        extends ElasticsearchRepository<MenuItemDocument, String> {
//
//    List<MenuItemDocument> findByNameContaining(String name);
//
//    List<MenuItemDocument> findByCategoryName(String categoryName);
//}