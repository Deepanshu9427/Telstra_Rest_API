package au.com.telstra.simcardactivator.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivateSimRequest {
    private String iccid;
    private String custormerEmail;
}
