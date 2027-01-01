package de.oetting.bgp.gamingevent.controller;

import de.oetting.bgp.gamegroup.persistence.GameGroupRepository;
import de.oetting.bgp.gamingevent.ParticipationStatus;
import de.oetting.bgp.gamingevent.entity.GamingEventEntity;
import de.oetting.bgp.gamingevent.entity.GamingEventParticipantsEntity;
import de.oetting.bgp.gamingevent.entity.GamingEventParticipantsRepository;
import de.oetting.bgp.gamingevent.entity.GamingEventRepository;
import de.oetting.bgp.gamingevent.entity.Schedule;
import de.oetting.bgp.player.persistence.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.ZonedDateTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:gaming-event-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GamingEventControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private GamingEventRepository gamingEventRepository;
    @Autowired
    private GamingEventParticipantsRepository gamingEventParticipantsRepository;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private GameGroupRepository gameGroupRepository;


    @Test
    void getGamingEventReturnsEventFromDatabase() throws Exception {
        GamingEventEntity event = saveEvent("Spielabend");
        mockMvc.perform(get("/api/gamingEvents/{id}", event.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(event.getId()))
                .andExpect(jsonPath("$.description").value("Spielabend"));
    }

    @Test
    void listGamingEventsReturnsEventFromDatabase() throws Exception {
        var gameGroup = gameGroupRepository.findByName(TestDataSetup.TEST_GAME_GROUP_NAME).orElseThrow();
        GamingEventEntity event = saveEvent("Samstag");
        mockMvc.perform(get("/api/gameGroup/{id}/gamingEvents", gameGroup.getId())
                        .param("numberOfEvents", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + event.getId() + ")]").exists());
    }

    @Test
    void createGamingEventPersistsAndReturnsEvent() throws Exception {
        var gameGroup = gameGroupRepository.findByName(TestDataSetup.TEST_GAME_GROUP_NAME).orElseThrow();

        var sizeBefore = (gamingEventRepository.findByGameGroupId(gameGroup.getId(),
                PageRequest.of(0, 10))).size();

        String body = "{\"start\":1704067200000,\"gameGroupId\":"
                + gameGroup.getId() + ",\"description\":\"Neuer Abend\",\"schedule\":\"ONCE\"}";
        mockMvc.perform(post("/api/gameGroup/{id}/gamingEvents", gameGroup.getId())
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Neuer Abend"));
        assertThat(gamingEventRepository.findByGameGroupId(gameGroup.getId(),
                PageRequest.of(0, 10))).hasSize(sizeBefore + 1);
    }

    @Test
    void addPlayerPersistsParticipant() throws Exception {
        GamingEventEntity event = saveEvent("Mitspieler");
        var player = playerRepository.findByName(TestDataSetup.TEST_PLAYER_NAME).orElseThrow();
        mockMvc.perform(post("/api/gamingEvents/{id}/player", event.getId())
                        .contentType("application/json")
                        .content("{\"playerId\":" + player.getId()
                                + ",\"participationStatus\":\"CONFIRMED\",\"comment\":\"Dabei\"}"))
                .andExpect(status().isCreated());
        GamingEventParticipantsEntity participant = gamingEventParticipantsRepository
                .findByGamingEventIdAndParticipantId(event.getId(), player.getId()).orElseThrow();
        assertThat(participant.getParticipationStatus()).isEqualTo(ParticipationStatus.CONFIRMED);
    }

    @Test
    void updateParticipationStatusPersistsChange() throws Exception {
        GamingEventEntity event = saveEvent("Statusänderung");
        GamingEventParticipantsEntity participant = new GamingEventParticipantsEntity();
        participant.setGamingEvent(event);
        var player = playerRepository.findByName(TestDataSetup.TEST_PLAYER_NAME).orElseThrow();
        participant.setParticipant(player);
        participant.setParticipationStatus(ParticipationStatus.NOT_RESPONDED);
        gamingEventParticipantsRepository.save(participant);
        mockMvc.perform(put("/api/gamingEvents/{eventId}/player/{playerId}/status",
                        event.getId(), player.getId())
                        .contentType("application/json")
                        .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk());
        GamingEventParticipantsEntity updated = gamingEventParticipantsRepository
                .findByGamingEventIdAndParticipantId(event.getId(), player.getId()).orElseThrow();
        assertThat(updated.getParticipationStatus()).isEqualTo(ParticipationStatus.CONFIRMED);
    }

    @Test
    void deleteGamingEventRemovesEvent() throws Exception {
        GamingEventEntity event = saveEvent("Zu löschen");
        mockMvc.perform(delete("/api/gamingEvents/{id}", event.getId()))
                .andExpect(status().isOk());
        assertThat(gamingEventRepository.findById(event.getId())).isEmpty();
    }

    private GamingEventEntity saveEvent(String description) {
        var gameGroup = gameGroupRepository.findByName("Test group").orElseThrow();
        GamingEventEntity event = new GamingEventEntity();
        event.setGameGroup(gameGroup);
        event.setDescription(description);
        event.setStart(ZonedDateTime.now().plusDays(1));
        event.setSchedule(Schedule.ONCE);
        event.setParticipants(new ArrayList<>());
        event.setGames(new ArrayList<>());
        return gamingEventRepository.save(event);
    }
}
