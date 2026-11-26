package io.github.rizi920.rentledger;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LedgerApiIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long idOf(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    private long createLease(String rent, String start, String end) throws Exception {
        long owner = idOf(postJson("/api/owners", "{\"name\":\"Owner\"}").andExpect(status().isCreated()));
        long property = idOf(postJson("/api/properties",
                "{\"ownerId\":" + owner + ",\"label\":\"House 7\",\"city\":\"Rawalpindi\"}")
                .andExpect(status().isCreated()));
        String endJson = end == null ? "null" : "\"" + end + "\"";
        return idOf(postJson("/api/leases", "{\"propertyId\":" + property + ",\"tenantName\":\"Tenant\","
                + "\"monthlyRent\":" + rent + ",\"startDate\":\"" + start + "\",\"endDate\":" + endJson + "}")
                .andExpect(status().isCreated()));
    }

    @Test
    void fullFlowProducesOwnerStatement() throws Exception {
        long owner = idOf(postJson("/api/owners", "{\"name\":\"S. Ahmed\"}").andExpect(status().isCreated()));
        long property = idOf(postJson("/api/properties",
                "{\"ownerId\":" + owner + ",\"label\":\"Flat 2A\",\"city\":\"Islamabad\"}"));
        long lease = idOf(postJson("/api/leases", "{\"propertyId\":" + property
                + ",\"tenantName\":\"Tenant A\",\"monthlyRent\":100000,\"startDate\":\"2026-01-01\"}"));

        postJson("/api/leases/" + lease + "/payments",
                "{\"period\":\"2026-02\",\"amount\":70000,\"paidOn\":\"2026-02-03\"}")
                .andExpect(status().isCreated());

        mvc.perform(get("/api/owners/{id}/statements/{period}", owner, "2026-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDue").value(100000.0))
                .andExpect(jsonPath("$.totalCollected").value(70000.0))
                .andExpect(jsonPath("$.managementFee").value(5600.0))
                .andExpect(jsonPath("$.netPayout").value(64400.0))
                .andExpect(jsonPath("$.totalOutstanding").value(30000.0))
                .andExpect(jsonPath("$.lines[0].property").value("Flat 2A"));

        mvc.perform(get("/api/leases/{id}/payments", lease))
                .andExpect(jsonPath("$[0].period").value("2026-02"));
        mvc.perform(get("/api/owners/{id}/properties", owner))
                .andExpect(jsonPath("$[0].city").value("Islamabad"));
    }

    @Test
    void rejectsOverpaymentAndPaymentsOutsideTheLease() throws Exception {
        long lease = createLease("50000", "2026-03-01", "2026-08-31");

        postJson("/api/leases/" + lease + "/payments",
                "{\"period\":\"2026-03\",\"amount\":40000,\"paidOn\":\"2026-03-02\"}").andExpect(status().isCreated());
        postJson("/api/leases/" + lease + "/payments",
                "{\"period\":\"2026-03\",\"amount\":20000,\"paidOn\":\"2026-03-09\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Payment of 20000 exceeds the 10000.00 still due for 2026-03"));
        postJson("/api/leases/" + lease + "/payments",
                "{\"period\":\"2026-09\",\"amount\":100,\"paidOn\":\"2026-09-01\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsOverlappingLeaseOnTheSameProperty() throws Exception {
        long lease = createLease("30000", "2026-01-01", null);
        long property = json.readTree(mvc.perform(get("/api/leases/{id}", lease)).andReturn()
                .getResponse().getContentAsString()).get("propertyId").asLong();

        postJson("/api/leases", "{\"propertyId\":" + property
                + ",\"tenantName\":\"Second\",\"monthlyRent\":30000,\"startDate\":\"2026-05-01\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void validatesInputAndUnknownIds() throws Exception {
        postJson("/api/owners", "{\"name\":\"\"}").andExpect(status().isBadRequest());
        postJson("/api/leases", "{\"propertyId\":1,\"tenantName\":\"X\",\"monthlyRent\":0,\"startDate\":\"2026-01-01\"}")
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/owners/{id}", 987654)).andExpect(status().isNotFound());
        mvc.perform(get("/api/owners/{id}/statements/{period}", 987654, "2026-01")).andExpect(status().isNotFound());
    }

    @Test
    void servesOpenApiDocument() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/owners/{id}/statements/{period}']").exists());
    }
}
