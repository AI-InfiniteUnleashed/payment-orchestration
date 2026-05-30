package payment.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressDTO {

    private String line1;
    private String line2;
    private String city;
    private String state;

    @Pattern(regexp = "^[0-9]{6}$", message = "Invalid pincode")
    private String pincode;

    private String country;
}