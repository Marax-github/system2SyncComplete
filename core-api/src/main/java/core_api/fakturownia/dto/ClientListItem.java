package core_api.fakturownia.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

public record ClientListItem(

        Long id,
        @JsonProperty("client_id") String clientId,
        @JsonProperty("name") String name,
        @JsonProperty("tax_no") String taxNo,
        @JsonProperty("post_code") String postCode,
        @JsonProperty("city") String city,
        @JsonProperty("street") String street,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        @JsonProperty("country") String country,
        @JsonProperty("email") String email,
        @JsonProperty("phone") String phone,
        @JsonProperty("www") String www,
        @JsonProperty("created_at_api") String createdAtApi,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("updated_at") String updatedAt,
        @JsonProperty("kind") String kind,
        @JsonProperty("shortcut") String shortcut,
        @JsonProperty("note") String note,
        @JsonProperty("use_delivery_address") String useDeliveryAddress,
        @JsonProperty("delivery_address") String deliveryAddress,
        @JsonProperty("company") String company,
        @JsonProperty("mobile_phone") String mobilePhone,
        @JsonProperty("tax_no_check") String taxNoCheck,
        @JsonProperty("balance") String balance


) {}












