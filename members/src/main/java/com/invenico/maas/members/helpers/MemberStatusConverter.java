package com.invenico.maas.members.helpers;

import com.invenico.maas.members.enums.MemberStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter()
public class MemberStatusConverter implements AttributeConverter<MemberStatus, String> {

    @Override
    public String convertToDatabaseColumn(MemberStatus status) {
        return (status == null) ? null : status.name();
    }

    @Override
    public MemberStatus convertToEntityAttribute(String dbData) {
        return (dbData == null) ? null : MemberStatus.valueOf(dbData);
    }
}
