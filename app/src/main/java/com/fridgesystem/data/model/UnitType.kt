package com.fridgesystem.data.model

enum class UnitType(val displayName: String) {
    PIECE("个"),
    KILOGRAM("公斤"),
    GRAM("克"),
    BAG("袋"),
    BOTTLE("瓶"),
    BOX("盒"),
    LITER("升"),
    MILLILITER("毫升");

    companion object {
        fun fromStorage(value: String): UnitType {
            return entries.firstOrNull { it.name == value } ?: PIECE
        }
    }
}
