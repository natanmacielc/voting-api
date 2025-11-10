package br.com.natan.voting;

import br.com.natan.voting.presentation.dto.AgendaRequestDTO;
import br.com.natan.voting.presentation.dto.AgendaResponseDTO;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import br.com.natan.voting.presentation.dto.SessionResponseDTO;
import br.com.natan.voting.presentation.dto.VoteRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.fasterxml.jackson.databind.SerializationFeature.WRAP_ROOT_VALUE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Slf4j
public class VotingPerformanceIT {
    private record WorkerResult(List<Long> latenciesMs, long ok, long fail) {}
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(WRAP_ROOT_VALUE, false);
    @Autowired
    private MockMvc mockMvc;

    @Test
    void votingPerformanceTest() throws Exception {
        final AgendaResponseDTO agenda = createAgenda("perf-"+ UUID.randomUUID());
        final SessionResponseDTO session = createSession(agenda.getId());

        final int vus = Integer.parseInt(System.getProperty("perf.vus", "32"));
        final Duration duration = Duration.ofSeconds(Long.parseLong(System.getProperty("perf.durationSec", "60")));
        final int payloadSize = Integer.parseInt(System.getProperty("perf.payload", "256"));
        final long endAt = System.nanoTime() + duration.toNanos();

        final ExecutorService pool = Executors.newFixedThreadPool(vus);
        final List<Future<WorkerResult>> results = new ArrayList<>();
        for (int i = 0; i < vus; i++) {
            final String baseAssociate = "assoc-" + i + "-";
            results.add(pool.submit(() -> runWorker(agenda.getId(), session.getId(), baseAssociate, payloadSize, endAt)));
        }
        pool.shutdown();
        pool.awaitTermination(duration.toSeconds() + 120, TimeUnit.SECONDS);

        final List<Long> lat = new ArrayList<>();
        long ok = 0, fail = 0;
        for (Future<WorkerResult> f : results) {
            WorkerResult r = f.get();
            lat.addAll(r.latenciesMs);
            ok += r.ok;
            fail += r.fail;
        }

        assertFalse(lat.isEmpty());
        Collections.sort(lat);
        final long p95 = percentile(lat, 95);
        final long p99 = percentile(lat, 99);
        final double failRate = (ok + fail) == 0 ? 1.0 : ((double) fail / (ok + fail));
        final double throughput = (ok + fail) / (duration.toMillis() / 1000.0);

        log.info("perf: n={} ok={} fail={} failRate={} p95={} p99={} tps={}", (ok + fail), ok, fail, failRate, p95, p99, throughput);

        assertTrue(failRate < 0.01);
        assertTrue(p95 < 300);
        assertTrue(throughput >= 200);

        closeSession(agenda.getId(), session.getId());
    }

    private WorkerResult runWorker(Long agendaId, Long sessionId, String associatePrefix, int payloadSize, long endAt) throws Exception {
        final List<Long> lat = new ArrayList<>();
        long ok = 0, fail = 0;
        final ObjectWriter ow = MAPPER.writer();
        int i = 0;
        while (System.nanoTime() < endAt) {
            final VoteRequestDTO vote = new VoteRequestDTO();
            vote.setVote(true);
            vote.setAssociateId(associatePrefix + i++);
            final String json = ow.writeValueAsString(vote);
            final long t0 = System.nanoTime();
            final int sc = mockMvc.perform(
                            post("/v1/voting/" + agendaId + "/session/" + sessionId + "/vote")
                                    .contentType(APPLICATION_JSON)
                                    .accept(APPLICATION_JSON)
                                    .content(pad(json, payloadSize)))
                    .andReturn().getResponse().getStatus();
            final long t1 = System.nanoTime();
            if (sc == 201 || sc == 200 || sc == 202) {
                ok++;
                lat.add(TimeUnit.NANOSECONDS.toMillis(t1 - t0));
            } else {
                fail++;
            }
        }
        return new WorkerResult(lat, ok, fail);
    }

    private static String pad(String json, int target) {
        if (target <= 0) return json;
        final int diff = target - json.getBytes(StandardCharsets.UTF_8).length;
        if (diff <= 0) return json;
        return json.substring(0, json.length() - 1) + ",\"pad\":\"" + "x".repeat(diff) + "\"}";
    }

    private static long percentile(List<Long> sortedMs, int p) {
        if (sortedMs.isEmpty()) return Long.MAX_VALUE;
        final int idx = (int) Math.ceil(p / 100.0 * sortedMs.size()) - 1;
        return sortedMs.get(Math.max(0, Math.min(idx, sortedMs.size() - 1)));
    }

    private AgendaResponseDTO createAgenda(String name) throws Exception {
        final AgendaRequestDTO dto = new AgendaRequestDTO();
        dto.setName(name);
        dto.setDescription("perf");
        final String req = MAPPER.writer().writeValueAsString(dto);
        final String res = mockMvc.perform(
                        post("/v1/voting")
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON)
                                .content(req))
                .andReturn().getResponse().getContentAsString();
        return MAPPER.readValue(res, AgendaResponseDTO.class);
    }

    private SessionResponseDTO createSession(Long agendaId) throws Exception {
        final SessionRequestDTO dto = new SessionRequestDTO();
        dto.setDurationInS(60L);
        final String req = MAPPER.writer().writeValueAsString(dto);
        final String res = mockMvc.perform(
                        post("/v1/voting/" + agendaId + "/session")
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON)
                                .content(req))
                .andReturn().getResponse().getContentAsString();
        return MAPPER.readValue(res, SessionResponseDTO.class);
    }

    private void closeSession(Long agendaId, Long sessionId) throws Exception {
        mockMvc.perform(
                        patch("/v1/voting/" + agendaId + "/session/" + sessionId)
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON))
                .andReturn();
    }
}
