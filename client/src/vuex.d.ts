declare module 'vuex' {
  export * from 'vuex/types/index.d.ts'
  export * from 'vuex/types/helpers.d.ts'
  export * from 'vuex/types/logger.d.ts'
  export * from 'vuex/types/vue.d.ts'
}

declare module 'vue-state' {
  interface State {
    allTags: TagModel[],
    config: ConfigModel[]
  }

  interface ComponentCustomProperties {
    $store: Store<State>
  }
}
