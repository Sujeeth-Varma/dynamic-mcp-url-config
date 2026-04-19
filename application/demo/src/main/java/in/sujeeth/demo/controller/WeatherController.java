package in.sujeeth.demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RestController
@RequestMapping("/api/v1")
public class WeatherController {

    private final RestClient restClient;
    private final String openWeatherApiKey;

    public WeatherController(
            RestClient restClient,
            @Value("${openweatherapikey}") String openWeatherApiKey) {
        this.restClient = restClient;
        this.openWeatherApiKey = openWeatherApiKey;
    }
    @GetMapping("/getWeather")
    public ResponseEntity<String> getWeather(@RequestParam String city) {
        try {
            String weatherResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.openweathermap.org")
                            .path("/data/2.5/weather")
                            .queryParam("q", city)
                            .queryParam("appid", openWeatherApiKey)
                            .queryParam("units", "metric")
                            .build())
                    .retrieve()
                    .body(String.class);

            return ResponseEntity.ok(weatherResponse);
        } catch (RestClientException ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Failed to fetch weather for city: " + city);
        }
    }
}
