package com.olontsev.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public enum OperationType {
    WithDrawal,
    Deposit;
    @Converter(autoApply = true)
    public static class OperationTypeConverter
            implements AttributeConverter<OperationType, String> {

        @Override
        public String convertToDatabaseColumn(OperationType type) {
            return type.name();
        }

        @Override
        public OperationType convertToEntityAttribute(String dbData) {
            return OperationType.valueOf(dbData);
        }
    }
}
