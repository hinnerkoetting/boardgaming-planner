<script setup lang="ts">
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import { ref, type PropType, type Ref } from 'vue'
import { Game } from '@/model/Game'
import { addGame, updateGame } from '@/services/api/GameApiService'
import Message from 'primevue/message'
import type { ResponseWrapper } from '@/model/api/Response'

const emit = defineEmits(['game-added'])
const props = defineProps({
  mode: {
    type: String as PropType<'CREATE' | 'EDIT'>,
    required: true
  },
  game: {
    type: Object as PropType<Game | null>,
    required: false,
    default: null
  }
})

const name: Ref<string> = ref(props.game?.name || '')
const description: Ref<string> = ref(props.game?.description || '')
const imageUrl: Ref<string> = ref(props.game?.imageUrl || '')
const thumbnailUrl: Ref<string> = ref(props.game?.thumbnailUrl || '')
const url: Ref<string | null> = ref(props.game?.url || '')
const minPlayers: Ref<string | null> = ref(props.game?.minPlayers?.toString() || null)
const maxPlayers: Ref<string | null> = ref(props.game?.maxPlayers?.toString() || null)
const recommendedPlayers: Ref<string> = ref(props.game?.recommendedNumberOfPlayers.join(',') || '')
const bestPlayers: Ref<string> = ref(props.game?.bestNumberOfPlayers.join(',') || '')
const playingTimeMinutes: Ref<string | null> = ref(
  props.game?.playingTimeMinutes?.toString() || null
)
const videos = props.game?.videos || []

const errorMessage = ref('')

async function onClickAddGame() {
  const response = await createOrUpdateGame()
  if (response.success) {
    emit('game-added', response.success)
  } else {
    errorMessage.value = response.error?.detail || 'Error'
  }
}

async function createOrUpdateGame(): Promise<ResponseWrapper<Game>> {
  const game: Game = {
    name: name.value,
    description: description.value,
    imageUrl: imageUrl.value,
    thumbnailUrl: thumbnailUrl.value,
    id: props.game?.id || undefined,
    minPlayers: Number(minPlayers.value) || undefined,
    maxPlayers: Number(maxPlayers.value) || undefined,
    url: url.value || undefined,
    playingTimeMinutes: Number(playingTimeMinutes.value) || undefined,
    recommendedNumberOfPlayers: recommendedPlayers.value.split(',').map((it) => +it),
    bestNumberOfPlayers: bestPlayers.value.split('').map((it) => +it),
    addedToGameGroupDate: new Date().getTime(),
    videos
  }
  if (props.mode === 'CREATE') {
    return await addGame(game)
  } else {
    const response = await updateGame(game)
    if (response.success) {
      return {
        success: game,
        error: undefined
      }
    } else {
      return {
        success: undefined,
        error: response.error
      }
    }
  }
}
</script>

<template>
  <div class="wrapper">
    <Message
      severity="error"
      v-if="errorMessage"
    >
      {{ errorMessage }}
    </Message>
    <div class="item">
      Name
      <InputText
        name="name"
        v-model="name"
        placeholder="Name"
      />
    </div>
    <div class="item">
      Description
      <InputText
        name="description"
        v-model="description"
        placeholder="Description"
      />
    </div>
    <div class="item">
      URL
      <InputText
        v-model="url"
        placeholder="URL"
      />
    </div>
    <div class="item">
      Min. players
      <InputText
        v-model="minPlayers"
        placeholder="Min. players"
      />
    </div>
    <div class="item">
      Max. players
      <InputText
        v-model="maxPlayers"
        placeholder="Max. players"
      />
    </div>
    <div class="item">
      Recommended players
      <InputText
        v-model="recommendedPlayers"
        placeholder="Rec. players"
      />
    </div>
    <div class="item">
      Best players
      <InputText
        v-model="bestPlayers"
        placeholder="Best. players"
      />
    </div>
    <div class="item">
      Playing time (minutes)
      <InputText
        v-model="playingTimeMinutes"
        placeholder="Playing time (minutes"
      />
    </div>
    <div class="item">
      Image
      <InputText
        name="imageUrl"
        v-model="imageUrl"
        placeholder="imageUrl"
      />
    </div>
    <div class="item">
      Thumbnail
      <InputText
        name="thumbnailUrl"
        v-model="thumbnailUrl"
        placeholder="Thumbnail"
      />
    </div>

    <Button @click="onClickAddGame">
      Save
    </Button>
  </div>
</template>

<style scoped>
.wrapper {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex: 0 0 100%;
  width: 400px;
}
</style>
