package com.example.data.model

data class ProductStoreLink(
    val storeName: String,
    val url: String,
    val isPrimary: Boolean = false,
    val tagLine: String = "Official Store"
)

data class HuntedProductInfo(
    val query: String,
    val selectedStore: String,
    val storeUrl: String,
    val priceGuide: String = "Best verified online pricing",
    val description: String = "AI-matched product from premier shopping platforms",
    val alternativeStores: List<ProductStoreLink> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)
