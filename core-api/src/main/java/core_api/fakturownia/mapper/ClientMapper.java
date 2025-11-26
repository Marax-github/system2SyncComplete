package core_api.fakturownia.mapper;

import core_api.fakturownia.dto.ClientListItem;
import core_api.fakturownia.entity.ClientEntity;

import java.time.OffsetDateTime;

public final class ClientMapper {
    private ClientMapper() {}

    public static ClientEntity map(ClientListItem dto) {
        var e = new ClientEntity();
        e.setExtId(dto.id());
        e.setClientId(dto.clientId());
        e.setName(dto.name());
        e.setTaxNo(dto.taxNo());
        e.setPostCode(dto.postCode());
        e.setCity(dto.city());
        e.setStreet(dto.street());
        e.setFirstName(dto.firstName());
        e.setLastName(dto.lastName());
        e.setCountry(dto.country());
        e.setEmail(dto.email());
        e.setPhone(dto.phone());
        e.setWww(dto.www());
        e.setCreatedAtApi(parseOffset(dto.createdAtApi()));
        e.setCreatedAt(parseOffset(dto.createdAt()));
        e.setUpdatedAt(parseOffset(dto.updatedAt()));
        e.setKind(dto.kind());
        e.setShortcut(dto.shortcut());
        e.setNote(dto.note());
        e.setUseDeliveryAddress(dto.useDeliveryAddress());
        e.setDeliveryAddress(dto.deliveryAddress());
        e.setCompany(dto.company());
        e.setMobilePhone(dto.mobilePhone());
        e.setTaxNoCheck(dto.taxNoCheck());
        e.setBalance(dto.balance());
        return e;
    }

    private static OffsetDateTime parseOffset(String s) {
        return (s == null || s.isBlank()) ? null : OffsetDateTime.parse(s);
    }
}
