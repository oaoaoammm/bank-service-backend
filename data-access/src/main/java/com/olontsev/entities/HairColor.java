package com.olontsev.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public enum HairColor {
    Black,
    Blue,
    Green,
    Yellow,
    Orange,
    Pink,
    Purple,
    Violet,
    White,
    Brown;
    @Converter(autoApply = true)
    public static class HairColorConverter
            implements AttributeConverter<HairColor, String> {

        @Override
        public String convertToDatabaseColumn(HairColor color) {
            return color.name();
        }

        @Override
        public HairColor convertToEntityAttribute(String dbData) {
            return HairColor.valueOf(dbData);
        }
    }
}
