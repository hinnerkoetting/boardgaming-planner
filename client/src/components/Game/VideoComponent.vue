<template>
  <div>
    <h3>{{ video.title }}</h3>
    
    <iframe
      id="ytplayer"
      type="text/html"
      style="width: 100%; aspect-ratio: 16 / 9; border: 0;"
      :src="getYouTubeEmbedUrl(video.url)"
      allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
      referrerpolicy="strict-origin-when-cross-origin"
      allowfullscreen
      frameborder="0"
    />        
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

function getYouTubeEmbedUrl(videoUrl: string): string {
  const videoId = extractYouTubeVideoId(videoUrl);
  return `https://www.youtube.com/embed/${videoId}`;
}

function extractYouTubeVideoId(url: string): string | null {
  return url.split('v=')[1]?.split('&')[0] || null;
}

</script>