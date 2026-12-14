package kz.university.delivery;

import kz.university.delivery.entity.Customer;
import kz.university.delivery.entity.Delivery;
import kz.university.delivery.entity.DeliveryStatus;
import kz.university.delivery.repository.CourierRepository;
import kz.university.delivery.repository.CustomerRepository;
import kz.university.delivery.repository.DeliveryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DeliveryApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private CourierRepository courierRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    @DisplayName("USER өз жеткізілімдерінің тізімін қарай алады")
    void userCanListDeliveries() throws Exception {
        mockMvc.perform(get("/api/deliveries").with(httpBasic("customer@example.com", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trackingNumber", is("DEMO-0001")));
    }

    @Test
    @DisplayName("USER өз жеткізілімін ID арқылы аша алады")
    void userCanReadOwnDelivery() throws Exception {
        Delivery delivery = demoDelivery();
        mockMvc.perform(get("/api/deliveries/{id}", delivery.getId())
                        .with(httpBasic("customer@example.com", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CREATED")));
    }

    @Test
    @DisplayName("Жоқ жеткізілімге сұрау 404 қайтарады")
    void missingDeliveryReturns404() throws Exception {
        mockMvc.perform(get("/api/deliveries/999999")
                        .with(httpBasic("customer@example.com", "user123")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Дұрыс деректермен жеткізілім жасау 201 қайтарады")
    void validCreateReturns201() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .with(httpBasic("customer@example.com", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originAddress":"Алматы қаласындағы қойма",
                                  "destinationAddress":"Алматы қаласы, Достық көшесі, 5",
                                  "estimatedDeliveryDate":"2099-05-20"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("CREATED")))
                .andExpect(jsonPath("$.customerEmail", is("customer@example.com")));
    }

    @Test
    @DisplayName("Міндетті мекенжай бос болса, 400 қайтарады")
    void invalidCreateReturns400() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .with(httpBasic("customer@example.com", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originAddress":"Алматы қаласындағы қойма",
                                  "destinationAddress":"   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.destinationAddress").exists());
    }

    @Test
    @DisplayName("Қате электрондық пошта 400 қайтарады")
    void invalidCustomerEmailReturns400() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .with(httpBasic("customer@example.com", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originAddress":"Алматы қаласындағы қойма",
                                  "destinationAddress":"Алматы қаласы, Достық көшесі, 5",
                                  "customerEmail":"not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.customerEmail").exists());
    }

    @Test
    @DisplayName("Өткен жеткізу күні 400 қайтарады")
    void pastEstimatedDateReturns400() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .with(httpBasic("customer@example.com", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originAddress":"Алматы қаласындағы қойма",
                                  "destinationAddress":"Алматы қаласы, Достық көшесі, 5",
                                  "estimatedDeliveryDate":"2000-01-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.estimatedDeliveryDate").exists());
    }

    @Test
    @DisplayName("255 таңбадан ұзын мекенжай 400 қайтарады")
    void overlongAddressReturns400() throws Exception {
        String longAddress = "A".repeat(256);
        String requestBody = """
                {
                  "originAddress":"%s",
                  "destinationAddress":"Алматы қаласы, Достық көшесі, 5"
                }
                """.formatted(longAddress);
        mockMvc.perform(post("/api/deliveries")
                        .with(httpBasic("customer@example.com", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.originAddress").exists());
    }

    @Test
    @DisplayName("ADMIN жеткізілім мекенжайларын өзгерте алады")
    void adminCanUpdateDelivery() throws Exception {
        Delivery delivery = demoDelivery();
        mockMvc.perform(put("/api/deliveries/{id}", delivery.getId())
                        .with(httpBasic("admin@example.com", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originAddress":"Жаңартылған қойма",
                                  "destinationAddress":"Жаңартылған мекенжай",
                                  "estimatedDeliveryDate":"2099-06-10"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originAddress", is("Жаңартылған қойма")));
    }

    @Test
    @DisplayName("ADMIN жеткізілім күйін өзгерте алады")
    void adminCanChangeDeliveryStatus() throws Exception {
        Delivery delivery = demoDelivery();
        mockMvc.perform(patch("/api/deliveries/{id}/status", delivery.getId())
                        .with(httpBasic("admin@example.com", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_TRANSIT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("IN_TRANSIT")));
    }

    @Test
    @DisplayName("ADMIN курьер тағайындай алады")
    void adminCanAssignCourier() throws Exception {
        Delivery delivery = demoDelivery();
        Long courierId = courierRepository.findAll().get(0).getId();
        mockMvc.perform(patch("/api/deliveries/{id}/courier", delivery.getId())
                        .with(httpBasic("admin@example.com", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courierId\":" + courierId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ASSIGNED")))
                .andExpect(jsonPath("$.courierName", is("Демо курьер")));
    }

    @Test
    @DisplayName("ADMIN жеткізілімді жоя алады")
    void adminCanDeleteDelivery() throws Exception {
        Delivery delivery = demoDelivery();
        mockMvc.perform(delete("/api/deliveries/{id}", delivery.getId())
                        .with(httpBasic("admin@example.com", "admin123")))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Қорғалған endpoint авторизацияны талап етеді")
    void protectedEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/deliveries"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("USER әкімші endpoint-іне кіре алмайды")
    void userCannotOpenAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/ping")
                        .with(httpBasic("customer@example.com", "user123")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN әкімші endpoint-іне кіре алады")
    void adminCanOpenAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/ping")
                        .with(httpBasic("admin@example.com", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Әкімшіге кіруге рұқсат берілді")));
    }

    private Delivery demoDelivery() {
        Customer customer = customerRepository.findByEmailIgnoreCase("customer@example.com").orElseThrow();
        Delivery delivery = new Delivery();
        delivery.setTrackingNumber("TEST-" + System.nanoTime());
        delivery.setOriginAddress("Сынақ нүктесі");
        delivery.setDestinationAddress("Сынақ мекенжайы");
        delivery.setEstimatedDeliveryDate(LocalDate.now().plusDays(1));
        delivery.setStatus(DeliveryStatus.CREATED);
        delivery.setCustomer(customer);
        return deliveryRepository.saveAndFlush(delivery);
    }
}
