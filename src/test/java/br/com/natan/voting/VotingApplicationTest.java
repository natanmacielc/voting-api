package br.com.natan.voting;

import br.com.natan.voting.presentation.dto.AgendaRequestDTO;
import br.com.natan.voting.presentation.dto.AgendaResponseDTO;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import br.com.natan.voting.presentation.dto.SessionResponseDTO;
import br.com.natan.voting.presentation.dto.VoteRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static com.fasterxml.jackson.databind.SerializationFeature.WRAP_ROOT_VALUE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestMethodOrder(OrderAnnotation.class)
class VotingApplicationTest {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(WRAP_ROOT_VALUE, false);
    private static AgendaResponseDTO agendaResponseDTO;
    private static SessionResponseDTO sessionResponseDTO;
    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    public void givenVotingURIWithPost__thenVerifyResponse() throws Exception {
        final AgendaRequestDTO agendaRequestDTO = new AgendaRequestDTO();
        agendaRequestDTO.setName("test");
        agendaRequestDTO.setDescription("test");
        final ObjectWriter ow = MAPPER.writer().withDefaultPrettyPrinter();
        final String requestJson = ow.writeValueAsString(agendaRequestDTO);
        agendaResponseDTO = MAPPER.readValue(mockMvc.perform(
                        post("/v1/voting")
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON)
                                .content(requestJson)
                )
                .andExpect(status().isCreated())
                .andExpect(content().contentType("application/json"))
                .andReturn().getResponse().getContentAsString(), AgendaResponseDTO.class);
    }

    @Test
    @Order(2)
    public void givenSessionURIWithPost__thenVerifyResponse() throws Exception {
        final SessionRequestDTO sessionRequestDTO = new SessionRequestDTO();
        sessionRequestDTO.setDurationInS(1L);
        final ObjectWriter ow = MAPPER.writer().withDefaultPrettyPrinter();
        final String requestJson = ow.writeValueAsString(sessionRequestDTO);
        sessionResponseDTO = MAPPER.readValue(mockMvc.perform(
                        post("/v1/voting/" + agendaResponseDTO.getId() + "/session")
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON)
                                .content(requestJson)
                )
                .andExpect(status().isCreated())
                .andExpect(content().contentType("application/json"))
                .andReturn().getResponse().getContentAsString(), SessionResponseDTO.class);
    }

    @Test
    @Order(3)
    public void givenVoteURIWithPost__thenVerifyResponse() throws Exception {
        final VoteRequestDTO voteRequestDTO = new VoteRequestDTO();
        voteRequestDTO.setVote(true);
        voteRequestDTO.setAssociateId("123");
        final ObjectWriter ow = MAPPER.writer().withDefaultPrettyPrinter();
        final String requestJson = ow.writeValueAsString(voteRequestDTO);
        mockMvc.perform(
                        post("/v1/voting/" + agendaResponseDTO.getId() + "/session/" + sessionResponseDTO.getId() + "/vote")
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON)
                                .content(requestJson)
                )
                .andExpect(status().isCreated())
                .andExpect(content().contentType("application/json"));
    }

    @Test
    @Order(4)
    public void givenSessionURIWithPatch__thenVerifyResponse() throws Exception {
        Thread.sleep(1000);
        mockMvc.perform(
                        patch("/v1/voting/" + agendaResponseDTO.getId() + "/session/" + sessionResponseDTO.getId())
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }
}