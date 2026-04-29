//package com.foodapp.backend.documents;
//
//import jakarta.persistence.Id;
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import org.springframework.data.elasticsearch.annotations.Document;
//
//@Document(indexName = "menu_items")
//@Data
//@AllArgsConstructor
//@NoArgsConstructor
//@Builder
//public class MenuItemDocument {
//
//    @Id
//    private String id;
//
//    private String name;
//
//    private String description;
//
//    private String categoryName;
//
//    private Double price;
//
//    private Boolean isVeg;
//
//    private Boolean isAvailable;
//}