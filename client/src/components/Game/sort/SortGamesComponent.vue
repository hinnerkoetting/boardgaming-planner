
<template>
  <FloatLabel
    class="md:w-56 floatlabel"
    variant="on"
  >
    <Select
      v-model="sortBy"
      :options="sortOptions"
      option-label="label"
      option-value="value"
      @update:model-value="$emit('sort-type-changed', sortBy)"
      variant="filled" 
      class="w-full"     
      input-id="in_label"
    />
    <label for="in_label">Sort</label>
  </FloatLabel>
</template>

<script setup lang="ts">

import { FloatLabel, Select } from 'primevue';
import {SortService, type SortType} from '@/services/SortService';
import { onMounted, type PropType } from 'vue';

const sortBy = defineModel('sortBy', {
  type: String as PropType<SortType>,
  default: 'AVERAGE_RATING'
})

const emit = defineEmits<{  
   (e: 'sort-type-changed', sortType: SortType): void
}>()

const sortOptions: { label: string; value: SortType }[] = [
  { label: 'Average rating', value: 'AVERAGE_RATING' },
  { label: 'Date added', value: 'DATE_ADDED' },
  { label: 'Number of votes', value: 'NUMBER_OF_VOTES' },
  { label: 'Playing time', value: 'PLAYING_TIME' },
  { label: 'Name', value: 'ALPHABETICAL' },
]

const sortService = new SortService();

onMounted(async () => {
  const sortSettings = await sortService.loadSortSettings()
  if (sortSettings) {
    sortBy.value = sortSettings.sortType
  }
})


</script>

<style lang="css" scoped>
.floatlabel {
  display: inline-block;
}
</style>