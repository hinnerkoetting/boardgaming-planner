<template>
  <div>
    <h1>Config</h1>
    <div class="all">
      <h1>All values</h1>
      <div v-for="(item, index) in config" :key="item.key">
        <p>{{ item.key }}: {{ item.value }}</p>
      </div>
      <Message v-if="errorMessage" severity="error" class="full-width">{{ errorMessage }}</Message>
    </div>
    <div>
      <div>
        <h2>Boardgamegeek Import</h2>
        <h3>Languages to import</h3>
        <InputText v-model="videoLanguages" class="full-width" />
        <Button @click="updateVideoLanguage()">Update</Button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, type Ref } from 'vue'
import { ref } from 'vue'
import { loadConfig, loadTags } from '@/services/StoreApiService'
import type { ConfigKey, ConfigModel } from '@/model/ConfigModel'
import { Button, InputText, Message } from 'primevue'
import { updateConfig } from '@/services/api/ConfigApiService'

const config: Ref<ConfigModel[]> = ref([] as ConfigModel[])
const videoLanguages: Ref<string> = ref('[]')
const errorMessage: Ref<string> = ref('')


onMounted(async () => {
  config.value = await loadConfig(true)
  videoLanguages.value = config.value.find((item) => item.key === 'bgg.importLanguages')?.value || '[]'
})

function updateVideoLanguage() {
  update('bgg.importLanguages', videoLanguages.value)
}

function update(key: ConfigKey, value: string) {
  updateConfig({ key, value })
  config.value = config.value.map((item) => {
    if (item.key === key) {
      item.value = value
    }
    return item
  })
}


</script>

<style lang="css" scopes>
.all {
  margin-bottom: 32px;
}
</style>
