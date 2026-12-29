<template>
  <div>
    <h1 v-if="gameGroup?.type !== GameGroupType.PERSONAL">
      {{ gameGroup?.name || '' }}
    </h1>

    <div>
      <span v-if="gameGroup?.type !== GameGroupType.PERSONAL">
        <Button
          @click="playerDialogVisible = true"
          variant="link"
          class="link"
        >Players</Button>
      </span>
      <span v-if="gameGroup?.type !== GameGroupType.PERSONAL && showSettingsButton()">
        &#183;
      </span>
      <span v-if="showSettingsButton()">

        <Button
          @click="settingsDialogVisible = true"
          variant="link"
          class="link"
        >Settings</Button>
      </span>
    </div>

    <h2>
      Games
      <div id="sortAndFilter">
        <FilterGamesDialog
          :all-tags="tags"
          :all-games="allGames"
          :visible-games="displayedGames"
          :all-players="players"
          :number-of-players-in-group="players.length"
          @updated-filter="onUpdatedFilters"
          @opened="onDialogOpened"
          id="filter"
        />
        <SortGamesComponent        
          @sort-type-changed="onUpdatedSorter"
        />
      </div>
    </h2>
      
    <div
      v-if="isPartOfGroup"
      class="add-game"
    >    
      <h2>Add game</h2>      
      <AddGameToGroupComponent
        @game-added="onGameAdded"
        ref="addGameComponent"
      />
    </div>

    <GamesCollection
      v-if="displayedGames.length > 0"
      :games="displayedGames"
      :game-group-id="gameGroupId"
      :with-rate-button="isPartOfGroup"
      :with-tag-button="isPartOfGroup"
      @rating-opened="onDialogOpened"
      @game-rated="filterAndSort"
      :players="players"
      :last-visited-game-group="lastVisitedGameGroup"
      @game-removed="onGameRemoved"
      @tag-dialog-closed="filterAndSort"
    />


    <div v-if="gameGroup?.type === GameGroupType.PERSONAL">
      <ImportCollectionFromBggComponent @imported="gamesImported" />
    </div>

    <div class="bottom-buttons">
      <Button
        v-if="isPartOfGroup && gameGroup?.type != GameGroupType.PERSONAL"
        severity="danger"
        @click="onClickLeaveButton"
      >
        Leave group
      </Button>
      <Button
        v-if="!isPartOfGroup && gameGroup?.openForNewPlayers"
        severity="info"
        @click="onClickJoinButton"
      >
        Join
        group
      </Button>
    </div>

    <Dialog
      v-model:visible="playerDialogVisible"
      :modal="true"
      header="Players in group"
    >
      <PlayersInGroupComponent
        :players="players"
        :game-group-id="gameGroupId"
        @player-removed="onPlayerRemoved"
      />
    </Dialog>
    <Dialog
      v-model:visible="settingsDialogVisible"
      :modal="true"
      header="Settings"
    >
      <GameGroupSettingsComponent
        :game-group="gameGroup!"
        @game-group-updated="onGroupUpdated"
      />
    </Dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, type Ref } from 'vue'
import { ref } from 'vue'
import { GameGroup, GameGroupType } from '@/model/GameGroup'
import type { Game, RatedGame } from '@/model/Game'
import GamesCollection from '@/components/Game/GamesCollection.vue'
import router from '@/router'
import {
  addGameToGroup,
  addPlayerToGroup,
  fetchGamesInGroup,
  fetchPlayersInGroup,
  leaveGroup,
  loadGameGroup
} from '@/services/api/GameGroupApiService'
import Button from 'primevue/button'
import EventBus from '@/services/EventBus'
import { getCurrentPlayerId } from '@/services/LoginService'
import AddGameToGroupComponent from '@/components/Game/AddGameToGroupComponent.vue'
import { EventMessage } from '@/model/internal/EventMessage'
import type { TagModel } from '@/model/TagModel'
import FilterGamesDialog from '@/components/Game/filter/FilterGamesDialog.vue'
import { FilterService } from '@/services/FilterService'
import { subscribeToEventsOnGameGroup } from '@/services/ServerSentEvents'
import { useToast } from 'primevue/usetoast'
import { Dialog, type ToastMessageOptions } from 'primevue'
import type { GameGroupEvent } from '@/services/GameGroupEvent'
import { loadTags } from '@/services/StoreApiService'
import ImportCollectionFromBggComponent from './ImportCollectionFromBggComponent.vue'
import PlayersInGroupComponent from './PlayersInGroupComponent.vue'
import { type GameGroupMember } from '@/model/GameGroupMember'
import GameGroupSettingsComponent from './GameGroupSettingsComponent.vue'
import { amIGroupAdminOrOwner } from '@/services/GameGroupService'
import SortGamesComponent from '../Game/sort/SortGamesComponent.vue'
import { SortService, type SortType } from '@/services/SortService'

const gameGroup: Ref<GameGroup | null> = ref(null)
const players: Ref<GameGroupMember[]> = ref([])
const allGames: Ref<RatedGame[]> = ref([])
const displayedGames: Ref<RatedGame[]> = ref([])
const tags: Ref<TagModel[]> = ref([])
const isPartOfGroup = ref(false)
const playerDialogVisible = ref(false)
const settingsDialogVisible = ref(false)

const props = defineProps<{
  gameGroupId: number
}>()

const addGameComponent: Ref<typeof AddGameToGroupComponent | undefined> = ref(undefined)
const toast = useToast()
const lastVisitedGameGroupStored = localStorage.getItem('gameGroup_visited_' + props.gameGroupId)
const lastVisitedGameGroup = ref(
  (lastVisitedGameGroupStored && Number(lastVisitedGameGroupStored)) || 0
)

const sortService = new SortService();

onMounted(async () => {
  localStorage.setItem('gameGroup_visited_' + props.gameGroupId, new Date().getTime().toString())
  loadGameGroup(props.gameGroupId).then((result) => {
    gameGroup.value = result
  })
  loadPlayers()
  fetchGamesInGroup(props.gameGroupId).then((result) => {
    allGames.value = result
    filterAndSort()
  })
  loadTags().then((response) => {
    tags.value = response
  })
})

function loadPlayers() {
  fetchPlayersInGroup(props.gameGroupId).then((result) => {
    if (!result.success) {
      console.error('Error fetching players in group:', result.error!.detail)
      return
    }
    players.value = result.success
    isPartOfGroup.value = players.value.some((player) => player.id === getCurrentPlayerId())
    if (isPartOfGroup.value) {
      subscribeToEvents()
    }
    filterAndSort()
  })
}

async function subscribeToEvents() {
  subscribeToEventsOnGameGroup(props.gameGroupId, (data) => {
    const newToast = createToast(data)
    if (newToast) {
      toast.add(newToast)
    }
  })
}

function createToast(data: GameGroupEvent): ToastMessageOptions | undefined {
  if (data.sourcePlayerId === getCurrentPlayerId()) {
    return
  }
  if (data.eventType === 'GAME_ADDED') {
    return {
      severity: 'info',
      summary: `Game added by ${data.sourcePlayerName}`,
      detail: data.description,
      life: 3000
    }
  } else if (data.eventType === 'PLAYER_ADDED') {
    return {
      severity: 'info',
      summary: `Player added by ${data.sourcePlayerName}`,
      detail: data.description,
      life: 3000
    }
  } else if (data.eventType === 'RATING') {
    return {
      severity: 'info',
      summary: `Game rated by ${data.sourcePlayerName}`,
      detail: data.description,
      life: 3000
    }
  }
}

async function onGameAdded(game: Game, callback: (message: EventMessage) => void) {
  if (!game.id) {
    callback(new EventMessage('Game has no id', false))
    return
  }
  if (allGames.value.find((existingGame) => existingGame.id == game.id)) {
    callback(new EventMessage('Game already exists', false))
    return
  }
  const response = await addGameToGroup(props.gameGroupId, game.id!)
  if (response.error) {
    callback(new EventMessage(response.error.detail, false))
    return
  }
  const gameGroupGame: RatedGame = {
    ...game,
    rating: {
      myRating: undefined,
      numberOfVotes: 0,
      averageRating: 0,
      existsVeto: false
    },
    tags: {
      global: [],
      group: [],
      player: []
    }
  }
  allGames.value.push(gameGroupGame)

  callback(new EventMessage('Game added', true))
}

function sortGames() {
  displayedGames.value = sortService.sortWithStoredSettings(displayedGames.value)
}

async function onClickLeaveButton() {
  await leaveGroup(props.gameGroupId)
  EventBus.emit('gaming-group-removed')
  await router.push({ name: 'gameGroups' })
  router.go(0) // not sure why this is necessary, otherwise the page will not be displayed
}

async function onClickJoinButton() {
  await addPlayerToGroup(props.gameGroupId, getCurrentPlayerId())
  loadPlayers();
}

function onUpdatedFilters(filteredGames: RatedGame[]) {
  displayedGames.value = filteredGames
  filterAndSort()
}

function onUpdatedSorter(sortType: SortType) {  
  sortService.saveSortSettings({ sortType: sortType});
  filterAndSort()
}

function onDialogOpened() {
  addGameComponent.value?.reset()
}

function filterAndSort() {
  filterGames()
  sortGames()
}

function filterGames() {
  displayedGames.value = new FilterService().filterWithStoredSettings(allGames.value, players.value)
}

function gamesImported() {
  fetchGamesInGroup(props.gameGroupId).then((result) => {
    allGames.value = result
    filterAndSort()
  })
}

function onPlayerRemoved(player: GameGroupMember) {
  players.value = players.value.filter((p) => p.id !== player.id)
  filterAndSort()
}

function getMyPlayer(): GameGroupMember {
  return players.value.filter((p) => p.id === getCurrentPlayerId())[0]!
}

function onGroupUpdated(updatedGroup: GameGroup) {
  gameGroup.value = updatedGroup
  settingsDialogVisible.value = false
}

function showSettingsButton(): boolean {
  const myPlayer = getMyPlayer()
  return myPlayer && amIGroupAdminOrOwner(myPlayer) || false
}

function onGameRemoved(gameId: number) {
  displayedGames.value = displayedGames.value.filter((game) => game.id !== gameId)
  allGames.value = allGames.value.filter((game) => game.id !== gameId)
  filterAndSort()
}

</script>

<style lang="css" scoped>
h2 {
  margin-top: 16px;
  margin-bottom: 8px;
}

.filter {
  margin: 16x 0 16px 0;
}

.players:v-deep(tr) {
  --p-datatable-header-cell-background: var(--color-background);
  --p-datatable-row-background: var(--color-background);
}

.add-game {

  gap: 8px;
  margin-bottom: 8px;
  h2 {
    margin-bottom: 0px;
  }
}

.bottom-buttons {
  margin: 16px 0;
  gap: 8px;
}

#sortAndFilter {
  display: flex;
  gap: 8px;
  align-items: center;
}

#filter {
  height: 100%;
}
</style>
