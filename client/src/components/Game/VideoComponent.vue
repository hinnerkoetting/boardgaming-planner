<template>
  <div>
    {{ video.title }}
  </div>
</template>

<script setup lang="ts">
import type { Video } from '@/model/Video';
import type { PropType } from 'vue';


const props = defineProps({
  video: {
    type: Object as PropType<Video>,
    required: true
  }
})

</script>