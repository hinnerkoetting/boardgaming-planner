<template>
  <div>
    <h1>Calendar for {{ gameGroup?.name }}</h1>
    <router-link :to="{ name: 'gameGroup', params: { gameGroupId: gameGroupId } }">To games</router-link>

    <h2>
      <Button
        @click="onClickPreviousEvents"
        variant="link"
      >
        <i class="pi pi-chevron-circle-left" />
      </Button>
      <span v-if="rangeType == 'SMART'">
        Current events
      </span>
      <span v-if="rangeType == 'MONTH'">
        Events in {{ formatMonth(startTime) }}
      </span>
      <span v-if="rangeType == 'WEEK'">
        Events starting {{ formatWeek(startTime) }}
      </span>
      <Button
        @click="onClickNextEvents"
        variant="link"
      >
        <i class="pi pi-chevron-circle-right" />
      </Button>
    </h2>

    <Button
      @click="showDialog = true"
      label="Create event"
      style="margin-top: 8px"
    />
    <GamingEventsCollection
      v-if="gamingEvents.length > 0"
      :gaming-events="gamingEvents"
      :game-group-id="gameGroupId"
    />

    <br>

    <Button
      @click="onClickPreviousEvents"
      variant="link"
    >
      Previous month
    </Button>
    <Button
      @click="onClickNextEvents"
      variant="link"
    >
      Next month
    </Button>

    <Dialog
      v-model:visible="showDialog"
      modal
      header="Create event"
    >
      <div>
        <CreateGamingEventComponent
          :game-group-id="gameGroupId"
          @event-created="onEventCreated"
        />
      </div>
    </Dialog>
  </div>
</template>

<script setup lang="ts">
import CreateGamingEventComponent from '@/components/GamingEvents/CreateGamingEventComponent.vue'
import GamingEventsCollection from '@/components/GamingEvents/GamingEventsCollection.vue'
import type { GameGroup } from '@/model/GameGroup'
import type { GamingEvent } from '@/model/GamingEvent'
import router from '@/router'
import { loadGameGroup } from '@/services/api/GameGroupApiService'
import { fetchNextGamingEvents } from '@/services/api/GamingEventsApiService'
import { Button, Dialog } from 'primevue'
import { onMounted, ref, watch, type Ref } from 'vue'
import { useRoute } from 'vue-router'
import 'primeicons/primeicons.css'
import type { n } from 'vue-router/dist/createDataLoader-9945ac22.js'

const route = useRoute()

const gameGroup: Ref<GameGroup | null> = ref(null)
const gamingEvents: Ref<GamingEvent[]> = ref([])
const gameGroupId = Number(route.params.gameGroupId)
let startTime = new Date()
let endTime: Date | undefined = new Date()
let numberOfEvents: number | undefined = 5
type RangeType = 'MONTH' | 'WEEK' | 'SMART'
let rangeType: RangeType = 'SMART'

const showDialog = ref(false)

onMounted(async () => {
  if (route.query.startTime) {
    rangeType = route.query.rangeType as RangeType || 'MONTH'
  } else {
    rangeType = route.query.rangeType as RangeType || 'SMART'
  }
  
  startTime = determineStartOfCalendarTime()
  endTime = determineEndOfCalendarTime(startTime)
  numberOfEvents = determineNumberOfEvents()
  
  loadGameGroup(gameGroupId).then((result) => {
    gameGroup.value = result
  })
  fetchNextEvents()
})

watch(
  () => route.query.startTime,
  (newValue) => {
    if (newValue) {
      rangeType = route.query.rangeType as RangeType || 'MONTH'
      startTime = new Date(parseInt(route.query.startTime as string))
      fetchNextEvents()
    }
  }
)

function fetchNextEvents() {
  fetchNextGamingEvents(gameGroupId, startTime, endTime, numberOfEvents).then((events) => {
    const nextEvents =filterDuplicateEvents(
      events
        .map((e) => expand(e))
        .flat()
        .sort((a, b) => a.start - b.start)        
    )
    if (numberOfEvents !== undefined) {
      gamingEvents.value = nextEvents.slice(0, numberOfEvents)
    } else {
      gamingEvents.value = nextEvents
    }
  })
}

function determineStartOfCalendarTime(): Date {
  if (route.query.startTime) {
    return new Date(parseInt(route.query.startTime as string))
  } else {
    switch (rangeType) {
      case 'MONTH':
        return startOfCurrentMonth()
      case 'WEEK':
        const date = new Date()
        const day = date.getDay()
        const diff = date.getDate() - day + (day === 0 ? -6 : 1) // adjust when day is sunday
        date.setDate(diff)
        date.setHours(0, 0, 0, 0)
        return date
      case 'SMART':
        const yesterday = new Date()
        yesterday.setDate(yesterday.getDate() - 1);
        return yesterday;
    }    
  }  
}

function determineEndOfCalendarTime(startTime: Date): Date | undefined {  
  switch (rangeType) {
    case 'MONTH':
      const endDate = startOfCurrentMonth();
      endDate.setMonth(startTime.getMonth() + 1)
      return endDate      
    case 'WEEK':
      const date = new Date(startTime)
      const day = date.getDay()
      const diff = date.getDate() - day + (day === 0 ? -6 : 1) // adjust when day is sunday
      date.setDate(diff + 7)
      date.setHours(0, 0, 0, 0)
      return date
    case 'SMART':
      return undefined;
  }    
}

function determineNumberOfEvents(): number | undefined {  
  switch (rangeType) {
    case 'MONTH':
      return undefined;   
    case 'WEEK':
      return undefined;
    case 'SMART':
      return 5;
  }    
}

function startOfCurrentMonth(): Date {
  const date = new Date()
  date.setDate(1)
  date.setHours(0, 0, 0, 0)
  return date
}

function formatMonth(date: Date) {
  return date.toLocaleDateString(undefined, { month: 'long' })
}

function formatWeek(date: Date) {
  return date.toLocaleDateString(undefined, { month: 'long', weekday: "long" })
}

function filterDuplicateEvents(events: GamingEvent[]): GamingEvent[] {
  const uniqueEvents: GamingEvent[] = []

  for (let i = 0; i < events.length; i++) {
    const event = events[i] as GamingEvent
    if (i === events.length - 1) {
      uniqueEvents.push(event)
    } else {
      if (event.start === events[i + 1]?.start) {
        // Both events have same start time, we will include the non-recurring one. Which will probably not always work, but might be good enough for now.
        if (event.schedule === 'ONCE') {
          uniqueEvents.push(event)
        } else {
          uniqueEvents.push(events[i + 1] as GamingEvent)
        }
        i++
      } else {
        // non-duplicate
        uniqueEvents.push(event)
      }
    }
  }
  return uniqueEvents
}

function expand(event: GamingEvent): GamingEvent[] {
  const minInclusiveDate = startTime
  const maxInclusiveDate = increaseOneMonth(startTime)
  if (event.schedule === 'ONCE') {
    if (event.start <= maxInclusiveDate.getTime() && event.start >= minInclusiveDate.getTime()) {
      return [event]
    } else {
      return []
    }
  } else {
    let events: GamingEvent[] = []
    let recurringDate = determineScheduleStartDate(new Date(event.start), event.schedule).getTime()
    while (
      recurringDate <= maxInclusiveDate.getTime() &&
      recurringDate >= minInclusiveDate.getTime()
    ) {
      const newEvent = { ...event, start: recurringDate }

      if (event.schedule === 'WEEKLY') {
        recurringDate = recurringDate + 6.048e8
      } else if (event.schedule === 'MONTHLY') {
        recurringDate = increaseOneMonth(new Date(recurringDate)).getTime()
      } else {
        throw new Error(`Unknown schedule type: ${event.schedule}`)
      }
      events.push(newEvent)
    }
    return events
  }
}

function determineScheduleStartDate(scheduleBaseTime: Date, schedule: 'WEEKLY' | 'MONTHLY'): Date {
  const minInclusiveDate = startTime
  const maxInclusiveDate = increaseOneMonth(startTime)
  if (scheduleBaseTime >= startTime && scheduleBaseTime <= maxInclusiveDate) {
    return scheduleBaseTime
  }
  if (minInclusiveDate < scheduleBaseTime) {
    return scheduleBaseTime
  }
  const scheduleInterval = schedule === 'WEEKLY' ? 6.048e8 : 2.628e9 // 1 week in ms or 1 month in ms
  const numberOMissingSchedules = Math.floor(
    (minInclusiveDate.getTime() - scheduleBaseTime.getTime()) / scheduleInterval
  )
  const firstInclusiveDate =
    scheduleBaseTime.getTime() + (numberOMissingSchedules + 1) * scheduleInterval
  return new Date(firstInclusiveDate)
}

function increaseOneMonth(date: Date): Date {
  const newDate = new Date(date)
  newDate.setMonth(date.getMonth() + 1)
  return newDate
}

function decreaseOneMonth(date: Date): Date {
  const newDate = new Date(date)
  newDate.setMonth(date.getMonth() - 1)
  return newDate
}

function onEventCreated(gamingEvent: GamingEvent) {
  gamingEvents.value.push(gamingEvent)
  showDialog.value = false

  router.push({
    name: 'groupGamingEvent',
    params: {
      gamingEventId: gamingEvent.id,
      gameGroupId: gameGroupId
    }
  })
}

function onClickPreviousEvents() {
  router.replace({
    name: 'calendarOverview',
    params: {
      gameGroupId: gameGroupId
    },
    query: {
      startTime: decreaseOneMonth(startTime).getTime().toString(),
      rangeType: 'MONTH'
    }
  })
}

function onClickNextEvents() {
  router.replace({
    name: 'calendarOverview',
    params: {
      gameGroupId: gameGroupId
    },
    query: {
      startTime: increaseOneMonth(startTime).getTime().toString(),
      rangeType: 'MONTH'
    }
  })
}
</script>
