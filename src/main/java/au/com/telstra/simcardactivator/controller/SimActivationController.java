package au.com.telstra.simcardactivator.controller;

import au.com.telstra.simcardactivator.entity.ActivateSimRequest;
import au.com.telstra.simcardactivator.entity.ActuatorRequest;
import au.com.telstra.simcardactivator.entity.ActuatorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/activate-sim")
public class SimActivationController {
    @Autowired
    private  RestTemplate restTemplate;

    private static final String ACTUATOR_URL = "http://localhost:8444/actuate";

    @PostMapping
    public ResponseEntity<String> activateSim(@RequestBody ActivateSimRequest request) {

        ActuatorRequest actuatorRequest = new ActuatorRequest();
        actuatorRequest.setIccid(request.getIccid());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ActuatorRequest> httpEntity =
                new HttpEntity<>(actuatorRequest, headers);

        try {
            ResponseEntity<ActuatorResponse> actuatorResponse =
                    restTemplate.exchange(
                            ACTUATOR_URL,
                            HttpMethod.POST,
                            httpEntity,
                            ActuatorResponse.class
                    );

            boolean success = actuatorResponse.getBody() != null
                    && actuatorResponse.getBody().isSuccess();

            if (success) {
                System.out.println(
                        "SIM activation SUCCESS for ICCID: " + request.getIccid()
                );
                return ResponseEntity.ok("SIM activation successful");
            } else {
                System.out.println(
                        "SIM activation FAILED for ICCID: " + request.getIccid()
                );
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("SIM activation failed");
            }

        } catch (Exception e) {
            System.out.println("Actuator error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Actuator service unavailable");
        }
    }
}
