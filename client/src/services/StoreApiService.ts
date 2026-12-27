import { useStore } from '@/main'
import { fetchTags } from './api/TagApiService'
import type { TagModel } from '@/model/TagModel'
import { fetchConfig } from './api/ConfigApiService'
import type { ConfigModel } from '@/model/ConfigModel'

export async function loadTags(force?: boolean): Promise<TagModel[]> {
  const store = useStore()
  if (store.state.allTags.length > 0 && !force) {
    return store.state.allTags
  }

  const loadedTags = await fetchTags()
  store.commit('updateTags', loadedTags)
  return loadedTags
}

export async function loadConfig(force?: boolean): Promise<ConfigModel[]> {
  const store = useStore()
  if (store.state.config.length > 0 && !force) {
    return store.state.config
  }

  const loadedConfig = await fetchConfig()
  store.commit('updateConfig', loadedConfig)
  return loadedConfig
}
