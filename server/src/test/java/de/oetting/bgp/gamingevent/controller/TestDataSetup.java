package de.oetting.bgp.gamingevent.controller;

import de.oetting.bgp.entities.Player;
import de.oetting.bgp.gamegroup.persistence.GameGroupEntity;
import de.oetting.bgp.gamegroup.persistence.GameGroupRepository;
import de.oetting.bgp.gamegroup.persistence.GameGroupType;
import de.oetting.bgp.gamegroup.service.GameGroupService;
import de.oetting.bgp.player.persistence.PlayerRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class TestDataSetup {

    public static final String TEST_GAME_GROUP_NAME = "Test group";
    public static final String TEST_PLAYER_NAME = "USER-FOR-TESTS";

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private GameGroupRepository gameGroupRepository;

    @Autowired
    private GameGroupService gameGroupService;

    @Autowired
    private PlatformTransactionManager platformTransactionManager;

    @Autowired
    private TestConfiguration testConfiguration;

    @PostConstruct
    @Transactional
    public void init() {

        SecurityContextHolder.getContext().setAuthentication(testConfiguration.createTestAuthentication());
        new TransactionTemplate(platformTransactionManager).executeWithoutResult((__) -> {
            var player = createPlayer();
            var gameGroup = createGameGroup();

            gameGroupService.addPlayerById(player.getId(), gameGroup.getId());
        });
    }

    private Player createPlayer() {
        var player = new Player();
        player.setName(TEST_PLAYER_NAME);
        return playerRepository.save(player);
    }

    private GameGroupEntity createGameGroup() {
        var gameGroup = new GameGroupEntity();
        gameGroup.setName(TEST_GAME_GROUP_NAME);
        gameGroup.setOpenForNewPlayers(true);
        gameGroup.setType(GameGroupType.PUBLIC);
        return gameGroupRepository.save(gameGroup);
    }

}
