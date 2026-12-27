import type { ConfigModel } from '@/model/ConfigModel'
import { authorizedFetch } from './ApiService'
import { wrapEmptySuccessResponse, wrapResponse, type ResponseWrapper } from '@/model/api/Response'

export async function fetchConfig(): Promise<ConfigModel[]> {
  const response = await authorizedFetch('/api/config')
  return await response.json()
}

export async function deleteConfig(configKey: string): Promise<ResponseWrapper<boolean>> {
  const response = await authorizedFetch(`/api/tags/${configKey}`, {
    method: 'DELETE'
  })
  return wrapEmptySuccessResponse(response)
}

export async function createConfig(config: ConfigModel): Promise<ResponseWrapper<boolean>> {
  const response = await authorizedFetch('/api/config', {
    method: 'POST',
    body: JSON.stringify(config),
  })
  return wrapEmptySuccessResponse(response)
}

export async function updateConfig(config: ConfigModel): Promise<ResponseWrapper<boolean>> {
  const response = await authorizedFetch(`/api/config/${config.key}`, {
    method: 'PUT',
    body: JSON.stringify(config),
  })
  return await wrapEmptySuccessResponse(response)
}
